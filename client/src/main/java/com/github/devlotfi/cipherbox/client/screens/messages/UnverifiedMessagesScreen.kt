package com.github.devlotfi.cipherbox.client.screens.messages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.devlotfi.cipherbox.client.composables.chatmessage.ChatMessage
import com.github.devlotfi.cipherbox.client.navigation.LocalAuthenticatedNavigation
import com.github.devlotfi.cipherbox.client.providers.LocalSqlCipherDb
import com.github.devlotfi.cipherbox.shared.global.AppQueryCache
import com.github.devlotfi.cipherbox.shared.utils.RoomFlowData
import com.github.devlotfi.composequery.QueryClient
import com.github.devlotfi.composevstore.DataStore
import kotlinx.coroutines.flow.map

class UnverifiedMessagesScreenViewModel : ViewModel() {
  val dataStore = DataStore()
  val queryClient = QueryClient(viewModelScope, AppQueryCache.queryCache)
}

@Composable
fun UnverifiedMessagesScreen(
  modifier: Modifier = Modifier,
  viewModel: UnverifiedMessagesScreenViewModel = viewModel()
) {
  val scrollState = rememberLazyListState()
  val localAuthenticatedNavigation = LocalAuthenticatedNavigation.current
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
    LazyColumn(
      modifier = Modifier,
      contentPadding = PaddingValues(bottom = 50.dp),
      reverseLayout = true,
      state = scrollState
    ) {
      items(
        items = messages,
        key = { it.id }
      ) {
        ChatMessage(
          messageEntity = it,
          currentUserId = localAuthenticatedNavigation.userEntity.id,
          unverified = true,
          queryClient = viewModel.queryClient
        )
      }
    }
  }
}