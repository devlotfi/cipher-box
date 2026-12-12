package com.github.devlotfi.cipherbox.client.transport

import com.github.devlotfi.cipherbox.client.data.contact.ContactEntity
import com.github.devlotfi.cipherbox.client.data.user.UserEntity
import com.github.devlotfi.cipherbox.shared.crypto.AESGCMUtils
import com.github.devlotfi.cipherbox.shared.global.JsonInstances
import com.github.devlotfi.cipherbox.shared.transport.message.MessagePayload
import com.github.devlotfi.cipherbox.shared.transport.packet.Level1CipherPacket
import com.github.devlotfi.cipherbox.shared.transport.packet.Level2CipherPacket
import com.github.devlotfi.cipherbox.shared.transport.packet.SignedData
import org.example.utils.HKDFUtils
import org.example.utils.MLDSAUtils
import org.example.utils.MLKEMUtils

fun Level1CipherPacket.toSignedData(contactEntity: ContactEntity): SignedData {
  if (
    !MLDSAUtils.verify(
      signedDataJson,
      mlDsaData.signature,
      contactEntity.inboundSignaturePublicKey
    )
  ) throw Exception("Error")
  return JsonInstances.jsonInstance.decodeFromString<SignedData>(signedDataJson)
}

fun Level1CipherPacket.toLevel2CipherPacket(encryptionPublicKey: String): Level2CipherPacket {
  val messagePacketJson = JsonInstances.jsonInstance.encodeToString(this)
  val mlKemResult = MLKEMUtils.encapsulate(encryptionPublicKey)
  val salt = HKDFUtils.generateSalt()
  val aesGcmKey =
    HKDFUtils.deriveKey(mlKemResult.sharedSecret, salt, HkdfInfo.LEVEL2_CIPHER_PACKET)
  val aesGcmResult = AESGCMUtils.encrypt(messagePacketJson, aesGcmKey)

  return Level2CipherPacket(
    mlKemData = Level2CipherPacket.MLKEMData(
      encapsulation = mlKemResult.encapsulation,
    ),
    hkdfData = Level2CipherPacket.HKDFData(
      salt = salt,
      info = HkdfInfo.LEVEL2_CIPHER_PACKET
    ),
    aesGcmData = Level2CipherPacket.AESGCMData(
      ciphertext = aesGcmResult.ciphertext,
      iv = aesGcmResult.iv,
    )
  )
}

fun Level1CipherPacket.toMessagePayload(
  contactEntity: ContactEntity
): MessagePayload {
  val signedData = toSignedData(contactEntity)
  val currentSharedSecret =
    if (contactEntity.currentInboundSequencedEncryptionKeyPair.sequence == signedData.mlKemData.sequence) {
      MLKEMUtils.decapsulate(
        signedData.mlKemData.encapsulation,
        contactEntity.currentInboundSequencedEncryptionKeyPair.privateKey
      )
    } else null
  val nextSharedSecret =
    if (contactEntity.nextInboundSequencedEncryptionKeyPair.sequence == signedData.mlKemData.sequence) {
      MLKEMUtils.decapsulate(
        signedData.mlKemData.encapsulation,
        contactEntity.nextInboundSequencedEncryptionKeyPair.privateKey
      )
    } else null
  val sharedSecret = when {
    nextSharedSecret != null -> nextSharedSecret
    currentSharedSecret != null -> currentSharedSecret
    else -> throw Exception("Error")
  }
  val aesGcmKey = HKDFUtils.deriveKey(
    sharedSecret,
    signedData.hkdfData.salt,
    HkdfInfo.LEVEL1_CIPHER_PACKET
  )
  val messagePayloadJson = AESGCMUtils.decrypt(
    signedData.aesGcmData.ciphertext,
    signedData.aesGcmData.iv,
    aesGcmKey
  )
  println(messagePayloadJson)
  return JsonInstances.jsonInstance.decodeFromString<MessagePayload>(messagePayloadJson)
}

fun Level1CipherPacket.toMessagePayloadUnverified(
  userEntity: UserEntity
): MessagePayload {
  val signedData = JsonInstances.jsonInstance.decodeFromString<SignedData>(signedDataJson)
  val sharedSecret = MLKEMUtils.decapsulate(
    signedData.mlKemData.encapsulation,
    userEntity.encryptionPrivateKey
  )
  val aesGcmKey = HKDFUtils.deriveKey(
    sharedSecret,
    signedData.hkdfData.salt,
    HkdfInfo.LEVEL1_CIPHER_PACKET
  )
  val messagePayloadJson = AESGCMUtils.decrypt(
    signedData.aesGcmData.ciphertext,
    signedData.aesGcmData.iv,
    aesGcmKey
  )
  println(messagePayloadJson)
  return JsonInstances.jsonInstance.decodeFromString<MessagePayload>(messagePayloadJson)
}

fun Level2CipherPacket.toLevel1CipherPacket(userEntity: UserEntity): Level1CipherPacket {
  val sharedSecret = MLKEMUtils.decapsulate(
    mlKemData.encapsulation,
    userEntity.encryptionPrivateKey
  )
  val aesGcmKey = HKDFUtils.deriveKey(
    sharedSecret,
    hkdfData.salt,
    HkdfInfo.LEVEL2_CIPHER_PACKET
  )
  val level1CipherPacketJson = AESGCMUtils.decrypt(
    aesGcmData.ciphertext,
    aesGcmData.iv,
    aesGcmKey
  )
  println(level1CipherPacketJson)
  return JsonInstances.jsonInstance.decodeFromString<Level1CipherPacket>(level1CipherPacketJson)
}

fun MessagePayload.toLevel1CipherPacket(
  contactEntity: ContactEntity,
  userEntity: UserEntity
): Level1CipherPacket {
  val messagePayloadJson = JsonInstances.jsonInstance.encodeToString(this)
  val mlKemResult = MLKEMUtils.encapsulate(contactEntity.outboundSequencedEncryptionPublicKey.key)
  val salt = HKDFUtils.generateSalt()
  val aesGcmKey = HKDFUtils.deriveKey(mlKemResult.sharedSecret, salt, HkdfInfo.LEVEL1_CIPHER_PACKET)
  val aesGcmResult = AESGCMUtils.encrypt(messagePayloadJson, aesGcmKey)

  val signedData = SignedData(
    mlKemData = SignedData.MLKEMData(
      sequence = contactEntity.outboundSequencedEncryptionPublicKey.sequence,
      encapsulation = mlKemResult.encapsulation,
    ),
    hkdfData = SignedData.HKDFData(
      salt = salt,
      info = HkdfInfo.LEVEL1_CIPHER_PACKET
    ),
    aesGcmData = SignedData.AESGCMData(
      ciphertext = aesGcmResult.ciphertext,
      iv = aesGcmResult.iv,
    )
  )
  val signedDataJson = JsonInstances.jsonInstance.encodeToString(signedData)
  val signature = MLDSAUtils.sign(signedDataJson, userEntity.signaturePrivateKey)

  return Level1CipherPacket(
    userId = userEntity.id,
    signedDataJson = signedDataJson,
    mlDsaData = Level1CipherPacket.MLDSAData(
      signature = signature
    ),
  )
}