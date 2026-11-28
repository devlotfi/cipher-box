package com.github.devlotfi.cipherbox.shared.utils

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

fun itemShape(
  index: Int,
  totalItems: Int
): RoundedCornerShape {
  val large = 24.dp
  val small = 8.dp

  return when {
    totalItems == 1 -> RoundedCornerShape(large)

    index == 0 -> RoundedCornerShape(
      topStart = large,
      topEnd = large,
      bottomStart = small,
      bottomEnd = small
    )

    index == totalItems - 1 -> RoundedCornerShape(
      topStart = small,
      topEnd = small,
      bottomStart = large,
      bottomEnd = large
    )

    else -> RoundedCornerShape(small)
  }
}