package com.github.devlotfi.cipherbox.client.audio

import android.media.MediaCodec
import android.media.MediaFormat
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.ByteArrayDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import com.github.devlotfi.cipherbox.shared.transport.message.EncodedOpus
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

object AudioUtils {
  fun MediaFormat.csd(key: String): ByteArray? =
    getByteBuffer(key)?.let { bb ->
      val d = bb.duplicate()
      ByteArray(d.remaining()).also { d.get(it) }
    }

  fun nsBytes(ns: Long): ByteArray =
    ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(ns).array()

  fun opusHead(channels: Int, preSkip: Int): ByteArray =
    ByteBuffer.allocate(19).order(ByteOrder.LITTLE_ENDIAN).apply {
      put("OpusHead".toByteArray())
      put(1)                       // version
      put(channels.toByte())
      putShort(preSkip.toShort())
      putInt(AudioConstants.SAMPLE_RATE)
      putShort(0)                  // output gain
      put(0)                       // channel mapping family
    }.array()

  /** True if [b] looks like a valid OpusHead (magic "OpusHead" + at least 19 bytes). */
  private fun isOpusHead(b: ByteArray?): Boolean =
    b != null && b.size >= 19 && String(b, 0, 8, Charsets.US_ASCII) == "OpusHead"

  /** Pre-skip (samples) stored in bytes 10-11 of an OpusHead, little-endian. */
  private fun preSkipOf(head: ByteArray): Int =
    (head[10].toInt() and 0xFF) or ((head[11].toInt() and 0xFF) shl 8)

  fun encodeOpus(pcm: ByteArray, bitrate: Int): EncodedOpus {
    val mime = MediaFormat.MIMETYPE_AUDIO_OPUS
    val format = MediaFormat.createAudioFormat(mime, AudioConstants.SAMPLE_RATE, 1).apply {
      setInteger(MediaFormat.KEY_BIT_RATE, bitrate)
    }
    val codec = MediaCodec.createEncoderByType(mime)
    codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
    codec.start()

    val packets = ArrayList<ByteArray>()
    val times = ArrayList<Long>()
    var csd0: ByteArray? = null
    var csd1: ByteArray? = null
    var csd2: ByteArray? = null

    val info = MediaCodec.BufferInfo()
    val chunk = 1920 // 20 ms of 48 kHz mono 16-bit
    var offset = 0
    var inputDone = false
    var outputDone = false

    fun ptsUs() = offset / 2 * 1_000_000L / AudioConstants.SAMPLE_RATE

    while (!outputDone) {
      if (!inputDone) {
        val i = codec.dequeueInputBuffer(10_000)
        if (i >= 0) {
          val ib = codec.getInputBuffer(i)!!
          ib.clear()
          val n = minOf(chunk, pcm.size - offset, ib.remaining())
          if (n <= 0) {
            codec.queueInputBuffer(i, 0, 0, ptsUs(), MediaCodec.BUFFER_FLAG_END_OF_STREAM)
            inputDone = true
          } else {
            ib.put(pcm, offset, n)
            codec.queueInputBuffer(i, 0, n, ptsUs(), 0)
            offset += n
          }
        }
      }
      val o = codec.dequeueOutputBuffer(info, 10_000)
      when {
        o == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
          // Only assign when present so a partial format never overwrites a good value
          val f = codec.outputFormat
          f.csd("csd-0")?.let { csd0 = it }
          f.csd("csd-1")?.let { csd1 = it }
          f.csd("csd-2")?.let { csd2 = it }
        }

        o >= 0 -> {
          val ob = codec.getOutputBuffer(o)!!
          val isConfig = info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0
          if (info.size > 0) {
            val bytes = ByteArray(info.size)
            ob.position(info.offset)
            ob.limit(info.offset + info.size)
            ob.get(bytes)
            if (isConfig) {
              // Usually the OpusHead; keep it instead of dropping it
              if (csd0 == null) csd0 = bytes
            } else {
              packets += bytes
              times += info.presentationTimeUs
            }
          }
          codec.releaseOutputBuffer(o, false)
          if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
        }
      }
    }
    codec.stop(); codec.release()

    // Fallbacks for whatever the device encoder did not provide
    val head =
      csd0?.takeIf { isOpusHead(it) } ?: opusHead(1, AudioConstants.DEFAULT_PRE_SKIP_SAMPLES)
    val delayNs = preSkipOf(head) * 1_000_000_000L / AudioConstants.SAMPLE_RATE

    return EncodedOpus(
      packets, times,
      head,                          // csd-0: OpusHead
      csd1 ?: nsBytes(delayNs),      // csd-1: codec delay (ns, 8-byte LE)
      csd2 ?: nsBytes(AudioConstants.SEEK_PRE_ROLL_NS), // csd-2: seek preroll (ns, 8-byte LE)
    )
  }

// ------------------------------------------------------------ Opus decode

  fun decodeOpus(enc: EncodedOpus): ByteArray {
    val mime = MediaFormat.MIMETYPE_AUDIO_OPUS
    val format = MediaFormat.createAudioFormat(mime, AudioConstants.SAMPLE_RATE, 1).apply {
      setByteBuffer("csd-0", ByteBuffer.wrap(enc.csd0))
      setByteBuffer("csd-1", ByteBuffer.wrap(enc.csd1))
      setByteBuffer("csd-2", ByteBuffer.wrap(enc.csd2))
    }
    val codec = MediaCodec.createDecoderByType(mime)
    codec.configure(format, null, null, 0)
    codec.start()

    val out = ByteArrayOutputStream()
    val info = MediaCodec.BufferInfo()
    var next = 0
    var inputDone = false
    var outputDone = false

    while (!outputDone) {
      if (!inputDone) {
        val i = codec.dequeueInputBuffer(10_000)
        if (i >= 0) {
          if (next >= enc.packets.size) {
            codec.queueInputBuffer(i, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
            inputDone = true
          } else {
            val p = enc.packets[next]
            val ib = codec.getInputBuffer(i)!!
            ib.clear()
            ib.put(p)
            codec.queueInputBuffer(i, 0, p.size, enc.ptsUs[next], 0)
            next++
          }
        }
      }
      val o = codec.dequeueOutputBuffer(info, 10_000)
      if (o >= 0) {
        if (info.size > 0) {
          val ob = codec.getOutputBuffer(o)!!
          val bytes = ByteArray(info.size)
          ob.position(info.offset)
          ob.limit(info.offset + info.size)
          ob.get(bytes)
          out.write(bytes)
        }
        codec.releaseOutputBuffer(o, false)
        if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
      }
    }
    codec.stop(); codec.release()
    return out.toByteArray()
  }

// ---------------------------------------------------------------- Playback

  /** Wraps raw 16-bit mono PCM in a 44-byte WAV header (still entirely in RAM). */
  fun pcmToWav(pcm: ByteArray): ByteArray {
    val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
      put("RIFF".toByteArray()); putInt(36 + pcm.size); put("WAVE".toByteArray())
      put("fmt ".toByteArray()); putInt(16)
      putShort(1)                    // PCM
      putShort(1)                    // mono
      putInt(AudioConstants.SAMPLE_RATE)
      putInt(AudioConstants.SAMPLE_RATE * 2)        // byte rate
      putShort(2)                    // block align
      putShort(16)                   // bits per sample
      put("data".toByteArray()); putInt(pcm.size)
    }.array()
    return header + pcm
  }

  @OptIn(UnstableApi::class)
  fun ExoPlayer.loadPcm(pcm: ByteArray) {
    val wav = pcmToWav(pcm)
    val source = ProgressiveMediaSource
      .Factory(DataSource.Factory { ByteArrayDataSource(wav) })
      .createMediaSource(MediaItem.fromUri("memory:///recording.wav"))
    setMediaSource(source)
    prepare()
    playWhenReady = false
  }
}