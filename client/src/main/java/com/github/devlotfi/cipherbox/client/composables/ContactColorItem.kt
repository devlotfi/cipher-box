package com.github.devlotfi.cipherbox.client.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.github.devlotfi.cipherbox.client.data.contact.ContactColors

@Composable
fun ContactColorItem(
  modifier: Modifier = Modifier,
  color: ContactColors,
  selected: Boolean = false,
  onClick: () -> Unit = {}
) {
  Box(
    modifier = modifier
      .size(50.dp)
      .clip(RoundedCornerShape(20.dp))
      .background(color.color)
      .clickable(
        onClick = {
          onClick()
        }
      ),
    contentAlignment = Alignment.Center
  ) {
    if (selected) {
      Icon(
        imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.check_circle,
        contentDescription = null,
        tint = Color(0xE6FFFFFF)
      )
    }
  }
}