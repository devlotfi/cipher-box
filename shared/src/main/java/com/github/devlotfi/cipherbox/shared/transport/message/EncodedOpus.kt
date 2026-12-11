package com.github.devlotfi.cipherbox.shared.transport.message

import kotlinx.serialization.Serializable

@Serializable
class EncodedOpus(
  val packets: List<@Serializable(with = Base64ByteArraySerializer::class) ByteArray>,
  val ptsUs: List<Long>,
  @Serializable(with = Base64ByteArraySerializer::class) val csd0: ByteArray, // OpusHead
  @Serializable(with = Base64ByteArraySerializer::class) val csd1: ByteArray, // codec delay (ns, 8 bytes)
  @Serializable(with = Base64ByteArraySerializer::class) val csd2: ByteArray, // seek pre-roll (ns, 8 bytes)
) {
  val sizeBytes get() = packets.sumOf { it.size }
}