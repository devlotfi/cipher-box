package com.github.devlotfi.cipherbox.shared.composables

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.devlotfi.cipherbox.shared.global.FontFamilies

@Composable
fun BrandedTopBarWithStatus(
  appName: String,
  @DrawableRes logo: Int,
  modifier: Modifier = Modifier,
  navigationIcon: @Composable (() -> Unit) = {},
  actions: @Composable (RowScope.() -> Unit) = {},
  expandedHeight: Dp? = null,
  windowInsets: WindowInsets? = null,
  colors: TopAppBarColors? = null,
  scrollBehavior: TopAppBarScrollBehavior? = null,
  healthyStatus: Boolean = false
) {
  TopAppBar(
    modifier = modifier.clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)),
    expandedHeight = expandedHeight ?: TopAppBarDefaults.TopAppBarExpandedHeight,
    windowInsets = windowInsets ?: TopAppBarDefaults.windowInsets,
    colors = colors ?: TopAppBarDefaults.topAppBarColors(
      titleContentColor = MaterialTheme.colorScheme.onBackground,
    ),
    scrollBehavior = scrollBehavior,
    navigationIcon = navigationIcon,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          painter = painterResource(logo),
          contentDescription = null,
          modifier = Modifier.size(40.dp),
          tint = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.width(15.dp))
        Text(
          appName,
          fontSize = 25.sp,
          fontWeight = FontWeight.Light,
          fontFamily = FontFamilies.Silkscreen
        )
      }
    },
    actions = {
      Row(
        modifier = Modifier.padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        actions()

        Box(
          modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(
              if (healthyStatus) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.error
              }
            ),
          contentAlignment = Alignment.Center
        ) {
          if (healthyStatus) {
            Icon(
              imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.usb,
              contentDescription = null,
              modifier = modifier.size(25.dp),
              tint = MaterialTheme.colorScheme.onPrimary
            )
          } else {
            Icon(
              imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.usb_off,
              contentDescription = null,
              modifier = modifier.size(20.dp),
              tint = MaterialTheme.colorScheme.onError
            )
          }
        }
      }
    },
  )
}