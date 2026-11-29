package com.github.devlotfi.cipherbox.client.transport

import com.github.devlotfi.cipherbox.client.data.message.MessageEntity
import com.github.devlotfi.cipherbox.shared.transport.packet.IdentifiedRequest
import com.github.devlotfi.cipherbox.shared.transport.packet.Level1CipherPacket
import com.github.devlotfi.cipherbox.shared.transport.packet.Level2CipherPacket
import kotlinx.serialization.Serializable

@Serializable
data class PendingOutboundGatewayPacket(
  override val requestId: String,
  val level2CipherPacket: Level2CipherPacket,
  val level1CipherPacket: Level1CipherPacket,
  val messageEntity: MessageEntity,
) : IdentifiedRequest