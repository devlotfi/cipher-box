package com.github.devlotfi.cipherbox.client.data.receivedpacket

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.github.devlotfi.cipherbox.shared.transport.packet.InboundGatewayPacket
import kotlinx.serialization.Serializable

@Entity()
@Serializable
data class ReceivedPacketEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Int = 0,
  val inboundGatewayPacket: InboundGatewayPacket
)