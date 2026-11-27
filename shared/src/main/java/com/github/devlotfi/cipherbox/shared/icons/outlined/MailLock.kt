package com.github.devlotfi.cipherbox.shared.icons.outlined

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
public val mail_lock: ImageVector
  get() {
    if (_mail_lock != null) {
      return _mail_lock!!
    }
    _mail_lock =
      ImageVector.Builder(
        name = "mail_lock",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
      )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(4f, 20f)
            quadTo(3.18f, 20f, 2.59f, 19.41f)
            reflectiveQuadTo(2f, 18f)
            verticalLineTo(6f)
            quadTo(2f, 5.18f, 2.59f, 4.59f)
            reflectiveQuadTo(4f, 4f)
            horizontalLineTo(20f)
            quadToRelative(0.83f, 0f, 1.41f, 0.59f)
            quadTo(22f, 5.18f, 22f, 6f)
            verticalLineTo(9f)
            quadToRelative(0f, 0.42f, -0.29f, 0.71f)
            reflectiveQuadTo(21f, 10f)
            reflectiveQuadTo(20.29f, 9.71f)
            reflectiveQuadTo(20f, 9f)
            verticalLineTo(8f)
            lineToRelative(-7.48f, 4.67f)
            quadToRelative(-0.13f, 0.08f, -0.26f, 0.11f)
            reflectiveQuadTo(12f, 12.83f)
            reflectiveQuadTo(11.74f, 12.79f)
            reflectiveQuadTo(11.48f, 12.68f)
            lineTo(4f, 8f)
            verticalLineTo(18f)
            horizontalLineTo(15f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(16f, 19f)
            reflectiveQuadToRelative(-0.29f, 0.71f)
            reflectiveQuadTo(15f, 20f)
            horizontalLineTo(4f)
            close()
            moveToRelative(8f, -9f)
            lineTo(20f, 6f)
            horizontalLineTo(4f)
            lineToRelative(8f, 5f)
            close()
            moveTo(4f, 18f)
            verticalLineTo(15f)
            quadTo(4f, 12.93f, 4f, 11.46f)
            reflectiveQuadTo(4f, 10f)
            verticalLineTo(8f)
            verticalLineTo(8.25f)
            quadTo(4f, 8.13f, 4f, 7.94f)
            reflectiveQuadTo(4f, 7.52f)
            quadTo(4f, 7.02f, 4f, 6.77f)
            reflectiveQuadTo(4f, 6.8f)
            verticalLineTo(6f)
            verticalLineTo(6.8f)
            quadTo(4f, 6.52f, 4f, 6.79f)
            reflectiveQuadTo(4f, 7.52f)
            quadTo(4f, 7.77f, 4f, 7.96f)
            reflectiveQuadTo(4f, 8.25f)
            verticalLineTo(8f)
            verticalLineTo(18f)
            close()
            moveToRelative(15f, 2f)
            quadToRelative(-0.43f, 0f, -0.71f, -0.29f)
            quadTo(18f, 19.43f, 18f, 19f)
            verticalLineTo(16f)
            quadToRelative(0f, -0.43f, 0.29f, -0.71f)
            reflectiveQuadTo(19f, 15f)
            verticalLineTo(14f)
            quadToRelative(0f, -0.83f, 0.59f, -1.41f)
            reflectiveQuadTo(21f, 12f)
            reflectiveQuadToRelative(1.41f, 0.59f)
            quadTo(23f, 13.18f, 23f, 14f)
            verticalLineToRelative(1f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(24f, 16f)
            verticalLineToRelative(3f)
            quadToRelative(0f, 0.43f, -0.29f, 0.71f)
            reflectiveQuadTo(23f, 20f)
            horizontalLineTo(19f)
            close()
            moveToRelative(1f, -5f)
            horizontalLineToRelative(2f)
            verticalLineTo(14f)
            quadToRelative(0f, -0.43f, -0.29f, -0.71f)
            reflectiveQuadTo(21f, 13f)
            reflectiveQuadToRelative(-0.71f, 0.29f)
            reflectiveQuadTo(20f, 14f)
            verticalLineToRelative(1f)
            close()
          }
        }
        .build()
    return _mail_lock!!
  }

private var _mail_lock: ImageVector? = null