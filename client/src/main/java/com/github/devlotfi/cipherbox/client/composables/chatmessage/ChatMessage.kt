package com.github.devlotfi.cipherbox.client.composables

import android.content.ClipData
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.unit.dp
import com.github.devlotfi.cipherbox.client.composables.chatmessage.ChatFileMessageBubble
import com.github.devlotfi.cipherbox.client.composables.chatmessage.ChatTextMessageBubble
import com.github.devlotfi.cipherbox.client.composables.chatmessage.ChatVoiceMessageBubble
import com.github.devlotfi.cipherbox.client.data.message.MessageEntity
import com.github.devlotfi.cipherbox.client.providers.LocalSqlCipherDb
import com.github.devlotfi.cipherbox.shared.icons.outlined.delete
import com.github.devlotfi.cipherbox.shared.transport.message.MessageData
import com.github.devlotfi.composequery.QueryClient
import com.github.devlotfi.composequery.rememberMutation
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun ChatMessage(
  modifier: Modifier = Modifier,
  messageEntity: MessageEntity,
  currentUserId: String,
  queryClient: QueryClient
) {
  val localSqlCipherDb = LocalSqlCipherDb.current
  val sqlCipherDb = requireNotNull(localSqlCipherDb.sqlCipherDbManager.db)
  val clipboard = LocalClipboard.current
  val scope = rememberCoroutineScope()

  val isMine = messageEntity.fromUserId == currentUserId
  val isPending = messageEntity.requestId != null
  var menuExpanded by remember { mutableStateOf(false) }

  val deleteMessageMutation = queryClient.rememberMutation {
    mutateKey = listOf("DELETE_MESSAGE", messageEntity.id)
    mutateFn { params: Unit ->
      sqlCipherDb.messageDao().delete(messageEntity)
    }
  }

  val time = remember(messageEntity.createdAt) {
    DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
      .withZone(ZoneId.systemDefault())
      .format(Instant.ofEpochMilli(messageEntity.createdAt))
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 2.dp),
    contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart,
  ) {
    // The menu is anchored to this Box so it opens right next to the bubble
    Box {
      when (val data = messageEntity.data) {
        is MessageData.Text -> ChatTextMessageBubble(
          text = data.text,
          time = time,
          isMine = isMine,
          isPending = isPending,
          onLongClick = { menuExpanded = true },
        )

        is MessageData.File -> ChatFileMessageBubble(
          data = data,
          time = time,
          isMine = isMine,
          isPending = isPending,
          onLongClick = { menuExpanded = true },
        )

        is MessageData.Voice -> ChatVoiceMessageBubble(
          data = data,
          time = time,
          isMine = isMine,
          isPending = isPending,
          onLongClick = { menuExpanded = true },
        )
      }

      DropdownMenuPopup(
        expanded = menuExpanded,
        onDismissRequest = { menuExpanded = false },
      ) {
        DropdownMenuGroup(
          shapes = MenuDefaults.groupShape(0, 1),
        ) {
          // Copy is only available for text messages
          (messageEntity.data as? MessageData.Text)?.let { textData ->
            DropdownMenuItem(
              text = { Text("Copy") },
              leadingIcon = {
                Icon(
                  imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.content_copy,
                  contentDescription = null
                )
              },
              onClick = {
                menuExpanded = false
                scope.launch {
                  clipboard.setClipEntry(
                    ClipEntry(ClipData.newPlainText("message", textData.text))
                  )
                }
              },
            )
          }

          DropdownMenuItem(
            text = { Text("Delete") },
            leadingIcon = {
              Icon(
                imageVector = delete,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
              )
            },
            onClick = {
              menuExpanded = false
              deleteMessageMutation.mutate(Unit)
            },
          )
        }
      }
    }
  }
}