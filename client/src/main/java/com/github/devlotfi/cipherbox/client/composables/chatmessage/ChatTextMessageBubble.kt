package com.github.devlotfi.cipherbox.client.composables.chatmessage

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun ChatTextMessageBubble(
  text: String,
  time: String,
  isMine: Boolean,
  isPending: Boolean,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val containerColor: Color
  val contentColor: Color
  when {
    !isMine -> {
      containerColor = MaterialTheme.colorScheme.surfaceVariant
      contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    }

    isPending -> {
      containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
      contentColor = MaterialTheme.colorScheme.onSurface
    }

    else -> {
      containerColor = MaterialTheme.colorScheme.primary
      contentColor = MaterialTheme.colorScheme.onPrimary
    }
  }

  val shape = RoundedCornerShape(
    topStart = 16.dp,
    topEnd = 16.dp,
    bottomStart = if (isMine) 16.dp else 4.dp,
    bottomEnd = if (isMine) 4.dp else 16.dp,
  )

  Surface(
    shape = shape,
    color = containerColor,
    contentColor = contentColor,
    modifier = modifier
      .widthIn(max = 300.dp)
      .clip(shape)
      .combinedClickable(
        onClick = {},
        onLongClick = onLongClick,
      ),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
    ) {
      Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
      )
      Spacer(Modifier.height(2.dp))
      Text(
        text = if (isMine && isPending) "$time · Not Delivered" else time,
        style = MaterialTheme.typography.labelSmall,
        color = contentColor.copy(alpha = 0.7f),
        textAlign = TextAlign.End,
      )
    }
  }
}