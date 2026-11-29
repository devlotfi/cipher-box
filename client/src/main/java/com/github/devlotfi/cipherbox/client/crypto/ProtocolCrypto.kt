package com.github.devlotfi.cipherbox.client.crypto

import com.github.devlotfi.cipherbox.client.data.SqlCipherDb
import com.github.devlotfi.cipherbox.client.data.contact.ContactEntity
import com.github.devlotfi.cipherbox.client.data.message.MessageEntity
import com.github.devlotfi.cipherbox.client.data.user.UserEntity
import com.github.devlotfi.cipherbox.client.services.ClientForegroundService
import com.github.devlotfi.cipherbox.client.transport.PendingOutboundGatewayPacket
import com.github.devlotfi.cipherbox.client.transport.TransportMethods
import com.github.devlotfi.cipherbox.client.transport.toLevel1CipherPacket
import com.github.devlotfi.cipherbox.client.transport.toLevel2CipherPacket
import com.github.devlotfi.cipherbox.client.transport.toMessagePayload
import com.github.devlotfi.cipherbox.client.transport.toSignedData
import com.github.devlotfi.cipherbox.shared.global.JsonInstances
import com.github.devlotfi.cipherbox.shared.transport.message.MessageData
import com.github.devlotfi.cipherbox.shared.transport.message.MessagePayload
import com.github.devlotfi.cipherbox.shared.transport.packet.Level2CipherPacket
import com.github.devlotfi.cipherbox.shared.transport.packet.OutboundGatewayPacket
import org.example.contact.SequencedEncryptionKeyPair
import org.example.contact.SequencedEncryptionPublicKey
import org.example.utils.MLKEMUtils
import java.util.UUID

object ProtocolCrypto {
  suspend fun receiveLevel2CipherPacket(
    level2CipherPacket: Level2CipherPacket,
    userEntity: UserEntity,
    sqlCipherDb: SqlCipherDb
  ) {
    val level1CipherPacket = level2CipherPacket.toLevel1CipherPacket(userEntity)
    println(
      "Recived packet: ${level1CipherPacket.userId} ${
        sqlCipherDb.contactDao().getAll().map { it.id }
      }"
    )
    val contactEntity = requireNotNull(sqlCipherDb.contactDao().getById(level1CipherPacket.userId))
    val messagePayload = level1CipherPacket.toMessagePayload(contactEntity)

    val signedData = try {
      level1CipherPacket.toSignedData(contactEntity)
    } catch (e: Exception) {
      val messageEntity = MessageEntity(
        fromUserId = level1CipherPacket.userId,
        toUserId = userEntity.id,
        data = messagePayload.toData(),
        verified = false,
      )
      sqlCipherDb.messageDao().insert(messageEntity)
      return
    }
    println("Recived sequence: ${signedData.mlKemData.sequence} ${contactEntity.username}")
    println(messagePayload)

    val newKeyPair = MLKEMUtils.generateKeyPair()
    val isNewerSequence =
      messagePayload.basePayload.publicKey.sequence > contactEntity.outboundSequencedEncryptionPublicKey.sequence
    val recipientHasNextSequence =
      signedData.mlKemData.sequence == contactEntity.nextInboundSequencedEncryptionKeyPair.sequence
    sqlCipherDb.contactDao().update(
      contactEntity.copy(
        outboundSequencedEncryptionPublicKey = if (isNewerSequence) {
          messagePayload.basePayload.publicKey
        } else contactEntity.outboundSequencedEncryptionPublicKey,

        currentInboundSequencedEncryptionKeyPair = if (recipientHasNextSequence) {
          contactEntity.nextInboundSequencedEncryptionKeyPair
        } else contactEntity.currentInboundSequencedEncryptionKeyPair,

        nextInboundSequencedEncryptionKeyPair = if (recipientHasNextSequence) {
          SequencedEncryptionKeyPair(
            sequence = contactEntity.nextInboundSequencedEncryptionKeyPair.sequence + 1,
            publicKey = newKeyPair.publicKey,
            privateKey = newKeyPair.privateKey
          )
        } else contactEntity.nextInboundSequencedEncryptionKeyPair,
      )
    )

    val messageEntity = MessageEntity(
      fromUserId = contactEntity.id,
      toUserId = userEntity.id,
      data = messagePayload.toData(),
      verified = true
    )
    sqlCipherDb.messageDao().insert(messageEntity)
  }

  fun sendMessage(
    messageData: MessageData,
    userEntity: UserEntity,
    contactEntity: ContactEntity,
    transportMethod: TransportMethods
  ) {
    val messageEntity = MessageEntity(
      fromUserId = userEntity.id,
      toUserId = contactEntity.id,
      data = messageData,
      verified = true
    )
    val messagePayload = messageData.toPayload(
      MessagePayload.BasePayload(
        id = messageEntity.messageId,
        publicKey = SequencedEncryptionPublicKey(
          sequence = contactEntity.nextInboundSequencedEncryptionKeyPair.sequence,
          key = contactEntity.nextInboundSequencedEncryptionKeyPair.publicKey
        ),
      )
    )
    val level1CipherPacket = messagePayload.toLevel1CipherPacket(contactEntity, userEntity)
    val level2CipherPacket =
      level1CipherPacket.toLevel2CipherPacket(contactEntity.outboundEncryptionPublicKey)
    val requestId = UUID.randomUUID().toString()
    val pendingOutboundGatewayPacket = PendingOutboundGatewayPacket(
      requestId = requestId,
      level2CipherPacket = level2CipherPacket,
      level1CipherPacket = level1CipherPacket,
      messageEntity = messageEntity
    )
    val outboundGatewayPacket = if (transportMethod == TransportMethods.MQTT) {
      OutboundGatewayPacket.DataMqtt(
        requestId = requestId,
        mqttTopic = contactEntity.mqttTopic,
        level2CipherPacket = level2CipherPacket
      )
    } else {
      OutboundGatewayPacket.DataTor(
        requestId = requestId,
        onionAddress = contactEntity.onionAddress,
        level2CipherPacket = level2CipherPacket
      )
    }
    // TODO pendingOutboundGatewayPackets.add(pendingOutboundGatewayPacket)

    val rawPayload =
      JsonInstances.jsonInstance.encodeToString<OutboundGatewayPacket>(
        outboundGatewayPacket
      )
    ClientForegroundService.send(rawPayload)
  }
}