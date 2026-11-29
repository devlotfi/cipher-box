package com.github.devlotfi.cipherbox.client.composables.chatmessage

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.devlotfi.cipherbox.shared.transport.message.MessageData

@Composable
fun ChatFileMessageBubble(
  data: MessageData.File,
  time: String,
  isMine: Boolean,
  isPending: Boolean,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .widthIn(max = 300.dp)
      .combinedClickable(
        onClick = {},
        onLongClick = onLongClick,
      ),
    horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
  ) {
    // TODO: file variant
    Text(
      text = "File (.${data.extension})",
      style = MaterialTheme.typography.bodyMedium,
    )
    Text(
      text = if (isMine && isPending) "$time · Sending…" else time,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}