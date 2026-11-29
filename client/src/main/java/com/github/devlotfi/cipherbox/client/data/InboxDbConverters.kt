package com.github.devlotfi.cipherbox.client.data

import androidx.room3.ColumnTypeConverter
import com.github.devlotfi.cipherbox.shared.global.JsonInstances
import com.github.devlotfi.cipherbox.shared.transport.packet.InboundGatewayPacket

class InboxDbConverters {
  @ColumnTypeConverter
  fun fromInboundGatewayPacket(value: InboundGatewayPacket): String =
    JsonInstances.jsonInstance.encodeToString(InboundGatewayPacket.serializer(), value)

  @ColumnTypeConverter
  fun toInboundGatewayPacket(value: String): InboundGatewayPacket =
    JsonInstances.jsonInstance.decodeFromString(InboundGatewayPacket.serializer(), value)
}
