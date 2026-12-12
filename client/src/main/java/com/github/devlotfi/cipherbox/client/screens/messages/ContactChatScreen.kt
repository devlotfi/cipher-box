package com.github.devlotfi.cipherbox.client.screens.messages

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CheckableDropdownMenuItem
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.material3.buttons.PlayPauseButton
import androidx.media3.ui.compose.material3.indicator.DurationText
import androidx.media3.ui.compose.material3.indicator.ProgressSlider
import com.github.devlotfi.cipherbox.client.audio.AudioConstants
import com.github.devlotfi.cipherbox.client.audio.AudioUtils
import com.github.devlotfi.cipherbox.client.audio.AudioUtils.loadPcm
import com.github.devlotfi.cipherbox.client.audio.PcmRecorder
import com.github.devlotfi.cipherbox.client.composables.ContactAvatar
import com.github.devlotfi.cipherbox.client.composables.chatmessage.ChatMessage
import com.github.devlotfi.cipherbox.client.crypto.ProtocolCrypto
import com.github.devlotfi.cipherbox.client.data.contact.ContactEntity
import com.github.devlotfi.cipherbox.client.navigation.AuthenticatedNavigationKeys
import com.github.devlotfi.cipherbox.client.navigation.LocalAuthenticatedNavigation
import com.github.devlotfi.cipherbox.client.providers.LocalSqlCipherDb
import com.github.devlotfi.cipherbox.client.services.ClientForegroundService
import com.github.devlotfi.cipherbox.client.transport.TransportMethods
import com.github.devlotfi.cipherbox.shared.composables.LoadingView
import com.github.devlotfi.cipherbox.shared.composables.TopBarWithStatus
import com.github.devlotfi.cipherbox.shared.global.AppQueryCache
import com.github.devlotfi.cipherbox.shared.icons.outlined.arrow_back
import com.github.devlotfi.cipherbox.shared.icons.outlined.mqtt
import com.github.devlotfi.cipherbox.shared.icons.outlined.send
import com.github.devlotfi.cipherbox.shared.icons.outlined.tor
import com.github.devlotfi.cipherbox.shared.provider.LocalSnackbar
import com.github.devlotfi.cipherbox.shared.transport.message.EncodedOpus
import com.github.devlotfi.cipherbox.shared.transport.message.MessageData
import com.github.devlotfi.cipherbox.shared.utils.RoomFlowData
import com.github.devlotfi.composequery.QueryClient
import com.github.devlotfi.composequery.rememberMutation
import com.github.devlotfi.composevstore.DataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ContentModes {
  TEXT,
  VOICE_MESSAGE,
  FILE
}

class ContactChatScreenViewModel : ViewModel() {
  val dataStore = DataStore()
  val queryClient = QueryClient(viewModelScope, AppQueryCache.queryCache)
}

@Composable
fun TextModeBottomContent(
  modifier: Modifier = Modifier,
  viewModel: ContactChatScreenViewModel,
  contactEntity: ContactEntity,
  transportMethod: TransportMethods,
) {
  val localAuthenticatedNavigation = LocalAuthenticatedNavigation.current
  val localSnackbar = LocalSnackbar.current
  val localSqlCipherDb = LocalSqlCipherDb.current
  val sqlCipherDB = requireNotNull(localSqlCipherDb.sqlCipherDbManager.db)
  var message by viewModel.dataStore.rememberStateInDataStore("CURRENT_MESSAGE") { "" }

  val sendTextMessageMutation = viewModel.queryClient.rememberMutation {
    mutateKey = listOf("SEND_TEXT_MESSAGE")
    mutateFn { params: Unit ->
      val messageData = MessageData.Text(
        text = message
      )
      message = ""
      ProtocolCrypto.sendMessage(
        messageData = messageData,
        userEntity = localAuthenticatedNavigation.userEntity,
        contactEntity = contactEntity,
        sqlCipherDb = sqlCipherDB,
        transportMethod = transportMethod
      )
    }
    onSuccess {
      println("Success")
    }
    onError {
      it.printStackTrace()
      viewModel.viewModelScope.launch { localSnackbar.snackbarHostState.showSnackbar("An error occured") }
    }
  }

  Column(
    modifier = Modifier.fillMaxWidth(),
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
          focusedIndicatorColor = Color.Transparent,
          unfocusedIndicatorColor = Color.Transparent,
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
            sendTextMessageMutation.mutate(Unit)
          }
        },
        enabled = !sendTextMessageMutation.loading
      ) {
        Icon(
          imageVector = send,
          contentDescription = null
        )
      }
    }
  }
}

@OptIn(UnstableApi::class)
@Composable
fun VoiceModeBottomContent(
  modifier: Modifier = Modifier,
  viewModel: ContactChatScreenViewModel,
  contactEntity: ContactEntity,
  transportMethod: TransportMethods
) {
  val context = LocalContext.current
  val localSnackbar = LocalSnackbar.current
  val localAuthenticatedNavigation = LocalAuthenticatedNavigation.current
  val localSqlCipherDb = LocalSqlCipherDb.current
  val sqlCipherDB = requireNotNull(localSqlCipherDb.sqlCipherDbManager.db)

  var recorder by remember { mutableStateOf<PcmRecorder?>(null) }
  val player = remember { ExoPlayer.Builder(context).build() }
  var isRecording by remember { mutableStateOf(false) }
  var loaded by remember { mutableStateOf(false) }   // is something loaded in the player?
  var busy by remember { mutableStateOf(false) }
  var encodedOpus by remember { mutableStateOf<EncodedOpus?>(null) }

  DisposableEffect(Unit) {
    onDispose {
      player.release()
      recorder?.stop()
    }
  }

  fun unload() {
    player.stop()
    player.clearMediaItems()
    encodedOpus = null
    loaded = false
  }

  fun startRecording() {
    unload()
    recorder = PcmRecorder().also { it.start() }
    isRecording = true
  }

  fun finishRecording() {
    val data = recorder?.stop()
    recorder = null
    isRecording = false
    if (data == null) return

    viewModel.viewModelScope.launch {
      busy = true
      val (decoded, encodedSize) = withContext(Dispatchers.Default) {
        val enc = AudioUtils.encodeOpus(data, AudioConstants.BIT_RATE)
        encodedOpus = enc
        AudioUtils.decodeOpus(enc) to enc.sizeBytes
      }
      val playable: ByteArray = decoded
      player.loadPcm(playable)
      loaded = true
      busy = false
    }
  }

  val permissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      startRecording()
    } else {
      viewModel.viewModelScope.launch {
        localSnackbar.snackbarHostState.showSnackbar("Permission denied")
      }
    }
  }

  fun onRecordClick() {
    when {
      isRecording -> finishRecording()
      ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
        PackageManager.PERMISSION_GRANTED -> startRecording()

      else -> permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
  }

  val sendVoiceMessageMutation = viewModel.queryClient.rememberMutation {
    mutateKey = listOf("SEND_VOICE_MESSAGE")
    mutateFn { params: Unit ->
      val encodedOpus = encodedOpus ?: return@mutateFn
      val messageData = MessageData.Voice(
        encodedOpus = encodedOpus
      )
      unload()
      ProtocolCrypto.sendMessage(
        messageData = messageData,
        userEntity = localAuthenticatedNavigation.userEntity,
        contactEntity = contactEntity,
        sqlCipherDb = sqlCipherDB,
        transportMethod = transportMethod
      )
    }
    onSuccess {
      println("Success")
    }
    onError {
      it.printStackTrace()
      viewModel.viewModelScope.launch { localSnackbar.snackbarHostState.showSnackbar("An error occured") }
    }
  }

  Column(
    modifier = Modifier.fillMaxWidth(),
  ) {
    if (loaded) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 10.dp)
          .padding(end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        PlayPauseButton(player)
        ProgressSlider(player, Modifier.weight(1f))
        DurationText(player)
      }
    } else {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 10.dp)
          .padding(end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        if (isRecording) {
          IconButton(
            modifier = Modifier.size(45.dp),
            colors = IconButtonDefaults.iconButtonColors(
              containerColor = MaterialTheme.colorScheme.error,
              contentColor = MaterialTheme.colorScheme.onError,
            ),
            onClick = {
              finishRecording()
            },
            enabled = !busy
          ) {
            Icon(
              imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.stop,
              contentDescription = null
            )
          }
        } else {
          IconButton(
            modifier = Modifier.size(45.dp),
            colors = IconButtonDefaults.iconButtonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            onClick = {
              onRecordClick()
            },
            enabled = !busy
          ) {
            Icon(
              imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.mic,
              contentDescription = null
            )
          }
        }

        Text(
          recorder?.let {
            "%02d:%02d".format(it.elapsedSeconds / 60, it.elapsedSeconds % 60)
          } ?: "00:00"
        )
      }
    }

    if (loaded) Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          modifier = Modifier.size(45.dp),
          colors = IconButtonDefaults.iconButtonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
          ),
          onClick = {
            unload()
          },
          enabled = !busy
        ) {
          Icon(
            imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.delete,
            contentDescription = null
          )
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          modifier = Modifier.size(45.dp),
          colors = IconButtonDefaults.iconButtonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
          onClick = {
            sendVoiceMessageMutation.mutate(Unit)
          },
          enabled = !sendVoiceMessageMutation.loading
        ) {
          Icon(
            imageVector = send,
            contentDescription = null
          )
        }
      }
    }
  }
}

@Composable
fun ContactChatScreen(
  modifier: Modifier = Modifier,
  viewModel: ContactChatScreenViewModel = viewModel(),
  contactEntity: ContactEntity
) {
  val scrollState = rememberLazyListState()
  val localAuthenticatedNavigation = LocalAuthenticatedNavigation.current
  val localSnackbar = LocalSnackbar.current
  val localSqlCipherDb = LocalSqlCipherDb.current
  val sqlCipherDB = requireNotNull(localSqlCipherDb.sqlCipherDbManager.db)
  var contentMode by viewModel.dataStore.rememberStateInDataStore("BOTTOM_BAR_MODE") { ContentModes.TEXT }
  var contentModeSelectExpanded by remember { mutableStateOf(false) }
  var transportMethod by viewModel.dataStore.rememberStateInDataStore("TRANSPORT_METHOD") { TransportMethods.MQTT }
  var transportSelectExpanded by remember { mutableStateOf(false) }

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
        Column(
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Box(modifier = modifier.wrapContentSize(Alignment.TopStart)) {
              Button(
                contentPadding = PaddingValues(horizontal = 10.dp),
                colors = ButtonColors(
                  containerColor = MaterialTheme.colorScheme.background,
                  contentColor = MaterialTheme.colorScheme.onBackground,
                  disabledContainerColor = MaterialTheme.colorScheme.background,
                  disabledContentColor = MaterialTheme.colorScheme.onBackground
                ),
                shape = RoundedCornerShape(10.dp),
                onClick = { transportSelectExpanded = true }
              ) {
                Row(
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  if (transportMethod == TransportMethods.MQTT) {
                    Icon(
                      imageVector = mqtt,
                      contentDescription = null
                    )
                    Text("MQTT")
                  } else if (transportMethod == TransportMethods.TOR) {
                    Icon(
                      imageVector = tor,
                      contentDescription = null
                    )
                    Text("Tor")
                  }
                }
              }

              DropdownMenuPopup(
                expanded = transportSelectExpanded,
                onDismissRequest = { transportSelectExpanded = false }
              ) {
                DropdownMenuGroup(
                  shapes = MenuDefaults.groupShape(0, 1),
                ) {
                  CheckableDropdownMenuItem(
                    text = { Text("MQTT") },
                    leadingIcon = {
                      Icon(
                        imageVector = mqtt,
                        contentDescription = null
                      )
                    },
                    checked = transportMethod == TransportMethods.MQTT,
                    onCheckedChange = {
                      transportMethod = TransportMethods.MQTT
                      transportSelectExpanded = false
                    },
                    shapes = MenuDefaults.itemShape(index = 0, count = 2)
                  )

                  CheckableDropdownMenuItem(
                    text = { Text("Tor") },
                    leadingIcon = {
                      Icon(
                        imageVector = tor,
                        contentDescription = null
                      )
                    },
                    checked = transportMethod == TransportMethods.TOR,
                    onCheckedChange = {
                      transportMethod = TransportMethods.TOR
                      transportSelectExpanded = false
                    },
                    shapes = MenuDefaults.itemShape(index = 1, count = 2)
                  )
                }
              }
            }

            Box(modifier = modifier.wrapContentSize(Alignment.TopStart)) {
              Button(
                contentPadding = PaddingValues(horizontal = 10.dp),
                colors = ButtonColors(
                  containerColor = MaterialTheme.colorScheme.background,
                  contentColor = MaterialTheme.colorScheme.onBackground,
                  disabledContainerColor = MaterialTheme.colorScheme.background,
                  disabledContentColor = MaterialTheme.colorScheme.onBackground
                ),
                shape = RoundedCornerShape(10.dp),
                onClick = { contentModeSelectExpanded = true }
              ) {
                Row(
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  if (contentMode == ContentModes.TEXT) {
                    Icon(
                      imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.notes,
                      contentDescription = null
                    )
                    Text("Text")
                  } else if (contentMode == ContentModes.VOICE_MESSAGE) {
                    Icon(
                      imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.mic,
                      contentDescription = null
                    )
                    Text("Voice")
                  }
                }
              }

              DropdownMenuPopup(
                expanded = contentModeSelectExpanded,
                onDismissRequest = { contentModeSelectExpanded = false }
              ) {
                DropdownMenuGroup(
                  shapes = MenuDefaults.groupShape(0, 1),
                ) {
                  CheckableDropdownMenuItem(
                    text = { Text("Text") },
                    leadingIcon = {
                      Icon(
                        imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.notes,
                        contentDescription = null
                      )
                    },
                    checked = contentMode == ContentModes.TEXT,
                    onCheckedChange = {
                      contentMode = ContentModes.TEXT
                      contentModeSelectExpanded = false
                    },
                    shapes = MenuDefaults.itemShape(index = 0, count = 2)
                  )

                  CheckableDropdownMenuItem(
                    text = { Text("Voice") },
                    leadingIcon = {
                      Icon(
                        imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.mic,
                        contentDescription = null
                      )
                    },
                    checked = contentMode == ContentModes.VOICE_MESSAGE,
                    onCheckedChange = {
                      contentMode = ContentModes.VOICE_MESSAGE
                      contentModeSelectExpanded = false
                    },
                    shapes = MenuDefaults.itemShape(index = 1, count = 2)
                  )
                }
              }
            }
          }

          when (contentMode) {
            ContentModes.TEXT -> TextModeBottomContent(
              viewModel = viewModel,
              contactEntity = contactEntity,
              transportMethod = transportMethod,
            )

            ContentModes.VOICE_MESSAGE -> VoiceModeBottomContent(
              viewModel = viewModel,
              contactEntity = contactEntity,
              transportMethod = transportMethod,
            )

            ContentModes.FILE -> {}
          }
        }
      }
    }
  ) { innerPadding ->
    if (messagesFlowData.loading) {
      LoadingView(
        modifier = Modifier
          .padding(innerPadding)
          .fillMaxSize(),
      )
    } else {
      LazyColumn(
        modifier = Modifier
          .padding(innerPadding),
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
            queryClient = viewModel.queryClient
          )
        }
      }
    }
  }
}