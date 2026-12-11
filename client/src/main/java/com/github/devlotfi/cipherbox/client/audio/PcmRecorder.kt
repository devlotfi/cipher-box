package com.github.devlotfi.cipherbox.client.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import java.io.ByteArrayOutputStream
import java.util.Timer
import kotlin.concurrent.fixedRateTimer
import kotlin.concurrent.thread

class PcmRecorder {
  @Volatile
  private var recording = false
  private var worker: Thread? = null
  private var timer: Timer? = null
  private val sink = ByteArrayOutputStream()

  /** Seconds elapsed since the recording started. Observable from Compose. */
  var elapsedSeconds by mutableIntStateOf(0)
    private set

  @SuppressLint("MissingPermission") // checked in the UI
  fun start() {
    val minBuf = AudioRecord.getMinBufferSize(
      AudioConstants.SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
    )
    if (minBuf <= 0) {
      error("Unsupported audio recording configuration")
    }

    val rec = AudioRecord(
      MediaRecorder.AudioSource.MIC, AudioConstants.SAMPLE_RATE,
      AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, minBuf * 2
    )

    sink.reset()
    elapsedSeconds = 0
    rec.startRecording()
    recording = true

    timer = fixedRateTimer(period = 1000L, initialDelay = 1000L) {
      elapsedSeconds++
    }

    worker = thread {
      val buf = ByteArray(minBuf)
      while (recording) {
        val n = rec.read(buf, 0, buf.size)
        if (n > 0) sink.write(buf, 0, n)
      }
      rec.stop()
      rec.release()
    }
  }

  /** Stops recording and returns the 16-bit mono PCM bytes. */
  fun stop(): ByteArray {
    recording = false
    timer?.cancel()
    timer = null
    worker?.join()
    return sink.toByteArray()
  }
}