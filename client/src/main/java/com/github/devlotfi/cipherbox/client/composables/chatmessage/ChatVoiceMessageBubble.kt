package com.github.devlotfi.cipherbox.client.composables.chatmessage

import androidx.annotation.OptIn
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.material3.buttons.PlayPauseButton
import androidx.media3.ui.compose.material3.indicator.DurationText
import androidx.media3.ui.compose.material3.indicator.ProgressSlider
import com.github.devlotfi.cipherbox.client.audio.AudioUtils
import com.github.devlotfi.cipherbox.client.audio.AudioUtils.loadPcm
import com.github.devlotfi.cipherbox.shared.transport.message.MessageData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

private val decodeLimiter = Semaphore(2)

@OptIn(UnstableApi::class)
@Composable
fun ChatVoiceMessageBubble(
  data: MessageData.Voice,
  time: String,
  isMine: Boolean,
  isPending: Boolean,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val player = remember { ExoPlayer.Builder(context).build() }
  var loaded by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    try {
      val decoded = decodeLimiter.withPermit {
        withContext(Dispatchers.Default) {
          AudioUtils.decodeOpus(data.encodedOpus)
        }
      }
      player.loadPcm(decoded)
      loaded = true
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      player.release()
    }
  }

  val containerColor: Color
  val contentColor: Color
  when {
    !isMine -> {
      containerColor = MaterialTheme.colorScheme.surfaceContainer
      contentColor = MaterialTheme.colorScheme.onBackground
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
      Row(
        modifier = Modifier
          .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        PlayPauseButton(player)
        ProgressSlider(
          modifier = Modifier.weight(1f),
          player = player,
          colors = if (isMine || isPending) {
            SliderDefaults.colors(
              thumbColor = MaterialTheme.colorScheme.onPrimary,
              activeTrackColor = MaterialTheme.colorScheme.onPrimary,
              inactiveTrackColor = MaterialTheme.colorScheme.onPrimary,
            )
          } else {
            SliderDefaults.colors()
          }
        )
        DurationText(player)
      }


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