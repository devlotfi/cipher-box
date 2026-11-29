package com.github.devlotfi.cipherbox.client.screens.messages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.devlotfi.cipherbox.client.composables.ContactAvatar
import com.github.devlotfi.cipherbox.client.crypto.ProtocolCrypto
import com.github.devlotfi.cipherbox.client.data.contact.ContactEntity
import com.github.devlotfi.cipherbox.client.navigation.AuthenticatedNavigationKeys
import com.github.devlotfi.cipherbox.client.navigation.LocalAuthenticatedNavigation
import com.github.devlotfi.cipherbox.client.providers.LocalSqlCipherDb
import com.github.devlotfi.cipherbox.client.services.ClientForegroundService
import com.github.devlotfi.cipherbox.client.transport.TransportMethods
import com.github.devlotfi.cipherbox.shared.composables.TopBarWithStatus
import com.github.devlotfi.cipherbox.shared.global.AppQueryCache
import com.github.devlotfi.cipherbox.shared.global.JsonInstances
import com.github.devlotfi.cipherbox.shared.icons.outlined.arrow_back
import com.github.devlotfi.cipherbox.shared.provider.LocalSnackbar
import com.github.devlotfi.cipherbox.shared.transport.message.MessageData
import com.github.devlotfi.cipherbox.shared.utils.RoomFlowData
import com.github.devlotfi.composequery.QueryClient
import com.github.devlotfi.composequery.rememberMutation
import com.github.devlotfi.composevstore.DataStore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class ContactChatScreenViewModel : ViewModel() {
  val dataStore = DataStore()
  val queryClient = QueryClient(viewModelScope, AppQueryCache.queryCache)
}

@Composable
fun ContactChatScreen(
  modifier: Modifier = Modifier,
  viewModel: ContactChatScreenViewModel = viewModel(),
  contactEntity: ContactEntity
) {
  val scrollState = rememberScrollState()
  val localAuthenticatedNavigation = LocalAuthenticatedNavigation.current
  val localSnackbar = LocalSnackbar.current
  val localSqlCipherDb = LocalSqlCipherDb.current
  val sqlCipherDB = requireNotNull(localSqlCipherDb.sqlCipherDbManager.db)
  var message by remember { mutableStateOf("") }

  val messagesFlow = remember {
    sqlCipherDB.messageDao().observeConversation(
      localAuthenticatedNavigation.userEntity.id,
      contactEntity.id
    )
      .map { RoomFlowData(loading = false, data = it) }
  }
  val messagesFlowData by messagesFlow.collectAsStateWithLifecycle(
    initialValue = RoomFlowData(
      loading = true
    )
  )
  val messages = messagesFlowData.data ?: listOf()

  val sendMessageMutation = viewModel.queryClient.rememberMutation {
    mutateKey = listOf("SEND_MESSAGE")
    mutateFn { params: Unit ->
      val messageData = MessageData.Text(
        text = message
      )
      ProtocolCrypto.sendMessage(
        messageData = messageData,
        userEntity = localAuthenticatedNavigation.userEntity,
        contactEntity = contactEntity,
        transportMethod = TransportMethods.MQTT
      )
    }
    onSuccess {
      message = ""
      println("Success")
    }
    onError {
      it.printStackTrace()
      viewModel.viewModelScope.launch { localSnackbar.snackbarHostState.showSnackbar("An error occured") }
    }
  }

  Scaffold(
    modifier = modifier,
    topBar = {
      TopBarWithStatus(
        healthyStatus = ClientForegroundService.isForegroundServiceActive && ClientForegroundService.isUsbConnected,
        navigationIcon = {
          IconButton(
            onClick = {
              localAuthenticatedNavigation.backStack.removeLastOrNull()
            }
          ) {
            Icon(
              imageVector = arrow_back,
              contentDescription = null,
            )
          }
        },
        title = {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            ContactAvatar(
              username = contactEntity.username,
              size = 40.dp,
              fontSize = 25.sp,
              backgroundColor = contactEntity.color.color
            )

            Text(
              contactEntity.username,
              fontSize = 20.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        },
        actions = {
          IconButton(
            onClick = {
              localAuthenticatedNavigation.backStack.add(
                AuthenticatedNavigationKeys.ContactOptions(
                  contactEntity
                )
              )
            }
          ) {
            Icon(
              imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.more_vert,
              contentDescription = null
            )
          }
        },
      )
    },
    bottomBar = {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
        color = MaterialTheme.colorScheme.surfaceContainer,
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

          TextField(
            value = message,
            onValueChange = { message = it },
            modifier = Modifier.weight(1f),
            placeholder = {
              Text("Message...")
            },
            shape = RoundedCornerShape(15.dp),
            maxLines = 5,
            colors = TextFieldDefaults.colors(
              focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
              unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
              unfocusedContainerColor = MaterialTheme.colorScheme.background,
              focusedContainerColor = MaterialTheme.colorScheme.background,
            )
          )

          IconButton(
            modifier = Modifier.size(45.dp),
            colors = IconButtonDefaults.iconButtonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            onClick = {
              if (message.isNotBlank()) {
                sendMessageMutation.mutate(Unit)
              }
            },
            enabled = true
          ) {
            Icon(
              imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.send,
              contentDescription = null
            )
          }
        }
      }
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .padding(innerPadding)
        .verticalScroll(scrollState)
        .padding(bottom = 50.dp)
    ) {
      Text(JsonInstances.jsonInstance.encodeToString(messages))
    }
  }
}