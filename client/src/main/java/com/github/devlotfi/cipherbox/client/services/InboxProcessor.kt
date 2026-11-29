package com.github.devlotfi.cipherbox.client.services

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.github.devlotfi.cipherbox.client.crypto.ProtocolCrypto
import com.github.devlotfi.cipherbox.client.data.InboxDb
import com.github.devlotfi.cipherbox.client.data.InboxDbHolder
import com.github.devlotfi.cipherbox.client.data.SqlCipherDb
import com.github.devlotfi.cipherbox.client.data.user.UserEntity
import com.github.devlotfi.cipherbox.client.navigation.LocalAuthenticatedNavigation
import com.github.devlotfi.cipherbox.client.providers.LocalSqlCipherDb
import com.github.devlotfi.cipherbox.shared.transport.packet.InboundGatewayPacket
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class InboxProcessorViewModel(
  val userEntity: UserEntity,
  val inboxDb: InboxDb,
  val sqlCipherDb: SqlCipherDb
) : ViewModel() {
  init {
    viewModelScope.launch {
      inboxDb.receivedPacketDao().observeAll()
        .filter { it.isNotEmpty() }
        .collect { batch ->
          println("PROCESSOR got ${batch.size}")
          batch.forEach { pending ->
            try {
              withContext(NonCancellable) {
                try {
                  when (pending.inboundGatewayPacket) {
                    is InboundGatewayPacket.Data -> {
                      ProtocolCrypto.receiveLevel2CipherPacket(
                        level2CipherPacket = pending.inboundGatewayPacket.level2CipherPacket,
                        userEntity = userEntity,
                        sqlCipherDb = sqlCipherDb
                      )
                    }

                    is InboundGatewayPacket.Ack -> {
                      val pendingMessage = sqlCipherDb.messageDao()
                        .getByRequestId(pending.inboundGatewayPacket.requestId)
                      if (pendingMessage != null) {
                        if (pending.inboundGatewayPacket.success) {
                          sqlCipherDb.messageDao().update(
                            pendingMessage.copy(
                              requestId = null
                            )
                          )
                        } else {
                          sqlCipherDb.messageDao().delete(pendingMessage)
                        }
                      }
                    }
                  }
                } catch (e: Exception) {
                  e.printStackTrace()
                } finally {
                  inboxDb.receivedPacketDao().delete(pending)
                }
              }
            } catch (e: Exception) {
              e.printStackTrace()
            }
          }
        }
    }
  }
}

@Composable
fun InboxProcessor() {
  val userEntity = LocalAuthenticatedNavigation.current.userEntity
  val localSqlCipherDb = LocalSqlCipherDb.current
  val sqlCipherDb = requireNotNull(localSqlCipherDb.sqlCipherDbManager.db)
  val inboxDb = requireNotNull(InboxDbHolder.inboxDbManager.db)

  // Calling viewModel() creates the VM, and its init block starts the pipeline.
  viewModel<InboxProcessorViewModel>(
    key = "inbox-processor", // adjust to your user identifier
    factory = viewModelFactory {
      initializer {
        InboxProcessorViewModel(
          userEntity = userEntity,
          sqlCipherDb = sqlCipherDb,
          inboxDb = inboxDb
        )
      }
    }
  )
}