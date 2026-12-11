package com.github.devlotfi.cipherbox.client.audio

object AudioConstants {
  const val SAMPLE_RATE = 48_000
  const val BIT_RATE = 12_000
  const val DEFAULT_PRE_SKIP_SAMPLES = 312        // 6.5 ms @ 48 kHz
  const val SEEK_PRE_ROLL_NS = 80_000_000L
}