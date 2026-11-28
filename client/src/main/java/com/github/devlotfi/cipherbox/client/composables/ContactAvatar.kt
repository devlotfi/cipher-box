package com.github.devlotfi.cipherbox.client.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ContactAvatar(
  username: String,
  backgroundColor: Color,
  modifier: Modifier = Modifier,
  size: Dp = 50.dp,
  fontSize: TextUnit = 30.sp,
  fontWeight: FontWeight = FontWeight.Bold,
  textColor: Color = Color(0xB3FFFFFF),
  shape: Shape = CircleShape
) {
  Box(
    modifier = modifier
      .size(size)
      .clip(shape)
      .background(backgroundColor),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = username.firstOrNull()?.uppercase() ?: "?",
      fontSize = fontSize,
      fontWeight = fontWeight,
      color = textColor
    )
  }
}
