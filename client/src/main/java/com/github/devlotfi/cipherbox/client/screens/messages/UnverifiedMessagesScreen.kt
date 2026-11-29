package com.github.devlotfi.cipherbox.client.screens.messages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.devlotfi.cipherbox.client.providers.LocalSqlCipherDb
import com.github.devlotfi.cipherbox.shared.global.JsonInstances
import com.github.devlotfi.cipherbox.shared.utils.RoomFlowData
import kotlinx.coroutines.flow.map

@Composable
fun UnverifiedMessagesScreen() {
  val scrollState = rememberScrollState()
  val localSqlCipherDb = LocalSqlCipherDb.current
  val sqlCipherDB = requireNotNull(localSqlCipherDb.sqlCipherDbManager.db)

  val messagesFlow = remember {
    sqlCipherDB.messageDao().observeUnverifiedMessages()
      .map { RoomFlowData(loading = false, data = it) }
  }
  val messagesFlowData by messagesFlow.collectAsStateWithLifecycle(
    initialValue = RoomFlowData(
      loading = true
    )
  )
  val messages = messagesFlowData.data ?: listOf()

  Column() {
    Text("Unverified Messages")
    Text(JsonInstances.jsonInstance.encodeToString(messages))
  }
}