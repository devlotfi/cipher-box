package com.github.devlotfi.cipherbox.client.screens.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.devlotfi.cipherbox.client.LocalNavigation
import com.github.devlotfi.cipherbox.client.ScreenNavigationKeys
import com.github.devlotfi.cipherbox.client.composables.AppItem

@Composable
fun AppsScreen(
  modifier: Modifier = Modifier
) {
  val scrollState = rememberScrollState()
  val localNavigation = LocalNavigation.current

  Column(
    modifier = modifier
      .fillMaxWidth()
      .verticalScroll(scrollState)
      .padding(10.dp)
      .padding(bottom = 50.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      AppItem(
        modifier = Modifier.weight(1f),
        title = "Messages",
        icon = com.github.devlotfi.cipherbox.shared.icons.outlined.chat,
        onClick = {
          localNavigation.backStack.add(ScreenNavigationKeys.MessagesApp)
        }
      )
      AppItem(
        modifier = Modifier.weight(1f),
        title = "Encrypter",
        icon = com.github.devlotfi.cipherbox.shared.icons.outlined.mail_lock
      )
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      AppItem(
        modifier = Modifier.weight(1f),
        title = "Files",
        icon = com.github.devlotfi.cipherbox.shared.icons.outlined.folder
      )
      AppItem(
        modifier = Modifier.weight(1f),
        title = "Transfer",
        icon = com.github.devlotfi.cipherbox.shared.icons.outlined.swap_vert
      )
    }
  }
}