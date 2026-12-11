package com.example.compose

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AppTypography
import com.github.devlotfi.cipherbox.shared.theme.backgroundDark
import com.github.devlotfi.cipherbox.shared.theme.backgroundDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.backgroundDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.backgroundLight
import com.github.devlotfi.cipherbox.shared.theme.backgroundLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.backgroundLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.errorContainerDark
import com.github.devlotfi.cipherbox.shared.theme.errorContainerDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.errorContainerDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.errorContainerLight
import com.github.devlotfi.cipherbox.shared.theme.errorContainerLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.errorContainerLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.errorDark
import com.github.devlotfi.cipherbox.shared.theme.errorDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.errorDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.errorLight
import com.github.devlotfi.cipherbox.shared.theme.errorLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.errorLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.inverseOnSurfaceDark
import com.github.devlotfi.cipherbox.shared.theme.inverseOnSurfaceDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.inverseOnSurfaceDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.inverseOnSurfaceLight
import com.github.devlotfi.cipherbox.shared.theme.inverseOnSurfaceLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.inverseOnSurfaceLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.inversePrimaryDark
import com.github.devlotfi.cipherbox.shared.theme.inversePrimaryDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.inversePrimaryDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.inversePrimaryLight
import com.github.devlotfi.cipherbox.shared.theme.inversePrimaryLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.inversePrimaryLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.inverseSurfaceDark
import com.github.devlotfi.cipherbox.shared.theme.inverseSurfaceDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.inverseSurfaceDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.inverseSurfaceLight
import com.github.devlotfi.cipherbox.shared.theme.inverseSurfaceLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.inverseSurfaceLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onBackgroundDark
import com.github.devlotfi.cipherbox.shared.theme.onBackgroundDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onBackgroundDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onBackgroundLight
import com.github.devlotfi.cipherbox.shared.theme.onBackgroundLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onBackgroundLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onErrorContainerDark
import com.github.devlotfi.cipherbox.shared.theme.onErrorContainerDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onErrorContainerDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onErrorContainerLight
import com.github.devlotfi.cipherbox.shared.theme.onErrorContainerLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onErrorContainerLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onErrorDark
import com.github.devlotfi.cipherbox.shared.theme.onErrorDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onErrorDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onErrorLight
import com.github.devlotfi.cipherbox.shared.theme.onErrorLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onErrorLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onPrimaryContainerDark
import com.github.devlotfi.cipherbox.shared.theme.onPrimaryContainerDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onPrimaryContainerDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onPrimaryContainerLight
import com.github.devlotfi.cipherbox.shared.theme.onPrimaryContainerLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onPrimaryContainerLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onPrimaryDark
import com.github.devlotfi.cipherbox.shared.theme.onPrimaryDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onPrimaryDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onPrimaryLight
import com.github.devlotfi.cipherbox.shared.theme.onPrimaryLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onPrimaryLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onSecondaryContainerDark
import com.github.devlotfi.cipherbox.shared.theme.onSecondaryContainerDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onSecondaryContainerDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onSecondaryContainerLight
import com.github.devlotfi.cipherbox.shared.theme.onSecondaryContainerLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onSecondaryContainerLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onSecondaryDark
import com.github.devlotfi.cipherbox.shared.theme.onSecondaryDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onSecondaryDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onSecondaryLight
import com.github.devlotfi.cipherbox.shared.theme.onSecondaryLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onSecondaryLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onSurfaceDark
import com.github.devlotfi.cipherbox.shared.theme.onSurfaceDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onSurfaceDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onSurfaceLight
import com.github.devlotfi.cipherbox.shared.theme.onSurfaceLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onSurfaceLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onSurfaceVariantDark
import com.github.devlotfi.cipherbox.shared.theme.onSurfaceVariantDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onSurfaceVariantDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onSurfaceVariantLight
import com.github.devlotfi.cipherbox.shared.theme.onSurfaceVariantLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onSurfaceVariantLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onTertiaryContainerDark
import com.github.devlotfi.cipherbox.shared.theme.onTertiaryContainerDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onTertiaryContainerDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onTertiaryContainerLight
import com.github.devlotfi.cipherbox.shared.theme.onTertiaryContainerLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onTertiaryContainerLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onTertiaryDark
import com.github.devlotfi.cipherbox.shared.theme.onTertiaryDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onTertiaryDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.onTertiaryLight
import com.github.devlotfi.cipherbox.shared.theme.onTertiaryLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.onTertiaryLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.outlineDark
import com.github.devlotfi.cipherbox.shared.theme.outlineDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.outlineDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.outlineLight
import com.github.devlotfi.cipherbox.shared.theme.outlineLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.outlineLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.outlineVariantDark
import com.github.devlotfi.cipherbox.shared.theme.outlineVariantDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.outlineVariantDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.outlineVariantLight
import com.github.devlotfi.cipherbox.shared.theme.outlineVariantLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.outlineVariantLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.primaryContainerDark
import com.github.devlotfi.cipherbox.shared.theme.primaryContainerDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.primaryContainerDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.primaryContainerLight
import com.github.devlotfi.cipherbox.shared.theme.primaryContainerLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.primaryContainerLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.primaryDark
import com.github.devlotfi.cipherbox.shared.theme.primaryDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.primaryDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.primaryLight
import com.github.devlotfi.cipherbox.shared.theme.primaryLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.primaryLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.scrimDark
import com.github.devlotfi.cipherbox.shared.theme.scrimDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.scrimDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.scrimLight
import com.github.devlotfi.cipherbox.shared.theme.scrimLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.scrimLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.secondaryContainerDark
import com.github.devlotfi.cipherbox.shared.theme.secondaryContainerDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.secondaryContainerDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.secondaryContainerLight
import com.github.devlotfi.cipherbox.shared.theme.secondaryContainerLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.secondaryContainerLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.secondaryDark
import com.github.devlotfi.cipherbox.shared.theme.secondaryDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.secondaryDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.secondaryLight
import com.github.devlotfi.cipherbox.shared.theme.secondaryLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.secondaryLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceBrightDark
import com.github.devlotfi.cipherbox.shared.theme.surfaceBrightDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceBrightDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceBrightLight
import com.github.devlotfi.cipherbox.shared.theme.surfaceBrightLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceBrightLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerDark
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerHighDark
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerHighDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerHighDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerHighLight
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerHighLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerHighLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerHighestDark
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerHighestDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerHighestDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerHighestLight
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerHighestLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerHighestLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerLight
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerLowDark
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerLowDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerLowDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerLowLight
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerLowLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerLowLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerLowestDark
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerLowestDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerLowestDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerLowestLight
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerLowestLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceContainerLowestLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceDark
import com.github.devlotfi.cipherbox.shared.theme.surfaceDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceDimDark
import com.github.devlotfi.cipherbox.shared.theme.surfaceDimDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceDimDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceDimLight
import com.github.devlotfi.cipherbox.shared.theme.surfaceDimLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceDimLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceLight
import com.github.devlotfi.cipherbox.shared.theme.surfaceLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceVariantDark
import com.github.devlotfi.cipherbox.shared.theme.surfaceVariantDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceVariantDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceVariantLight
import com.github.devlotfi.cipherbox.shared.theme.surfaceVariantLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.surfaceVariantLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.tertiaryContainerDark
import com.github.devlotfi.cipherbox.shared.theme.tertiaryContainerDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.tertiaryContainerDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.tertiaryContainerLight
import com.github.devlotfi.cipherbox.shared.theme.tertiaryContainerLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.tertiaryContainerLightMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.tertiaryDark
import com.github.devlotfi.cipherbox.shared.theme.tertiaryDarkHighContrast
import com.github.devlotfi.cipherbox.shared.theme.tertiaryDarkMediumContrast
import com.github.devlotfi.cipherbox.shared.theme.tertiaryLight
import com.github.devlotfi.cipherbox.shared.theme.tertiaryLightHighContrast
import com.github.devlotfi.cipherbox.shared.theme.tertiaryLightMediumContrast

private val lightScheme = lightColorScheme(
  primary = primaryLight,
  onPrimary = onPrimaryLight,
  primaryContainer = primaryContainerLight,
  onPrimaryContainer = onPrimaryContainerLight,
  secondary = secondaryLight,
  onSecondary = onSecondaryLight,
  secondaryContainer = secondaryContainerLight,
  onSecondaryContainer = onSecondaryContainerLight,
  tertiary = tertiaryLight,
  onTertiary = onTertiaryLight,
  tertiaryContainer = tertiaryContainerLight,
  onTertiaryContainer = onTertiaryContainerLight,
  error = errorLight,
  onError = onErrorLight,
  errorContainer = errorContainerLight,
  onErrorContainer = onErrorContainerLight,
  background = backgroundLight,
  onBackground = onBackgroundLight,
  surface = surfaceLight,
  onSurface = onSurfaceLight,
  surfaceVariant = surfaceVariantLight,
  onSurfaceVariant = onSurfaceVariantLight,
  outline = outlineLight,
  outlineVariant = outlineVariantLight,
  scrim = scrimLight,
  inverseSurface = inverseSurfaceLight,
  inverseOnSurface = inverseOnSurfaceLight,
  inversePrimary = inversePrimaryLight,
  surfaceDim = surfaceDimLight,
  surfaceBright = surfaceBrightLight,
  surfaceContainerLowest = surfaceContainerLowestLight,
  surfaceContainerLow = surfaceContainerLowLight,
  surfaceContainer = surfaceContainerLight,
  surfaceContainerHigh = surfaceContainerHighLight,
  surfaceContainerHighest = surfaceContainerHighestLight,
)

private val darkScheme = darkColorScheme(
  primary = primaryDark,
  onPrimary = onPrimaryDark,
  primaryContainer = primaryContainerDark,
  onPrimaryContainer = onPrimaryContainerDark,
  secondary = secondaryDark,
  onSecondary = onSecondaryDark,
  secondaryContainer = secondaryContainerDark,
  onSecondaryContainer = onSecondaryContainerDark,
  tertiary = tertiaryDark,
  onTertiary = onTertiaryDark,
  tertiaryContainer = tertiaryContainerDark,
  onTertiaryContainer = onTertiaryContainerDark,
  error = errorDark,
  onError = onErrorDark,
  errorContainer = errorContainerDark,
  onErrorContainer = onErrorContainerDark,
  background = backgroundDark,
  onBackground = onBackgroundDark,
  surface = surfaceDark,
  onSurface = onSurfaceDark,
  surfaceVariant = surfaceVariantDark,
  onSurfaceVariant = onSurfaceVariantDark,
  outline = outlineDark,
  outlineVariant = outlineVariantDark,
  scrim = scrimDark,
  inverseSurface = inverseSurfaceDark,
  inverseOnSurface = inverseOnSurfaceDark,
  inversePrimary = inversePrimaryDark,
  surfaceDim = surfaceDimDark,
  surfaceBright = surfaceBrightDark,
  surfaceContainerLowest = surfaceContainerLowestDark,
  surfaceContainerLow = surfaceContainerLowDark,
  surfaceContainer = surfaceContainerDark,
  surfaceContainerHigh = surfaceContainerHighDark,
  surfaceContainerHighest = surfaceContainerHighestDark,
)

private val mediumContrastLightColorScheme = lightColorScheme(
  primary = primaryLightMediumContrast,
  onPrimary = onPrimaryLightMediumContrast,
  primaryContainer = primaryContainerLightMediumContrast,
  onPrimaryContainer = onPrimaryContainerLightMediumContrast,
  secondary = secondaryLightMediumContrast,
  onSecondary = onSecondaryLightMediumContrast,
  secondaryContainer = secondaryContainerLightMediumContrast,
  onSecondaryContainer = onSecondaryContainerLightMediumContrast,
  tertiary = tertiaryLightMediumContrast,
  onTertiary = onTertiaryLightMediumContrast,
  tertiaryContainer = tertiaryContainerLightMediumContrast,
  onTertiaryContainer = onTertiaryContainerLightMediumContrast,
  error = errorLightMediumContrast,
  onError = onErrorLightMediumContrast,
  errorContainer = errorContainerLightMediumContrast,
  onErrorContainer = onErrorContainerLightMediumContrast,
  background = backgroundLightMediumContrast,
  onBackground = onBackgroundLightMediumContrast,
  surface = surfaceLightMediumContrast,
  onSurface = onSurfaceLightMediumContrast,
  surfaceVariant = surfaceVariantLightMediumContrast,
  onSurfaceVariant = onSurfaceVariantLightMediumContrast,
  outline = outlineLightMediumContrast,
  outlineVariant = outlineVariantLightMediumContrast,
  scrim = scrimLightMediumContrast,
  inverseSurface = inverseSurfaceLightMediumContrast,
  inverseOnSurface = inverseOnSurfaceLightMediumContrast,
  inversePrimary = inversePrimaryLightMediumContrast,
  surfaceDim = surfaceDimLightMediumContrast,
  surfaceBright = surfaceBrightLightMediumContrast,
  surfaceContainerLowest = surfaceContainerLowestLightMediumContrast,
  surfaceContainerLow = surfaceContainerLowLightMediumContrast,
  surfaceContainer = surfaceContainerLightMediumContrast,
  surfaceContainerHigh = surfaceContainerHighLightMediumContrast,
  surfaceContainerHighest = surfaceContainerHighestLightMediumContrast,
)

private val highContrastLightColorScheme = lightColorScheme(
  primary = primaryLightHighContrast,
  onPrimary = onPrimaryLightHighContrast,
  primaryContainer = primaryContainerLightHighContrast,
  onPrimaryContainer = onPrimaryContainerLightHighContrast,
  secondary = secondaryLightHighContrast,
  onSecondary = onSecondaryLightHighContrast,
  secondaryContainer = secondaryContainerLightHighContrast,
  onSecondaryContainer = onSecondaryContainerLightHighContrast,
  tertiary = tertiaryLightHighContrast,
  onTertiary = onTertiaryLightHighContrast,
  tertiaryContainer = tertiaryContainerLightHighContrast,
  onTertiaryContainer = onTertiaryContainerLightHighContrast,
  error = errorLightHighContrast,
  onError = onErrorLightHighContrast,
  errorContainer = errorContainerLightHighContrast,
  onErrorContainer = onErrorContainerLightHighContrast,
  background = backgroundLightHighContrast,
  onBackground = onBackgroundLightHighContrast,
  surface = surfaceLightHighContrast,
  onSurface = onSurfaceLightHighContrast,
  surfaceVariant = surfaceVariantLightHighContrast,
  onSurfaceVariant = onSurfaceVariantLightHighContrast,
  outline = outlineLightHighContrast,
  outlineVariant = outlineVariantLightHighContrast,
  scrim = scrimLightHighContrast,
  inverseSurface = inverseSurfaceLightHighContrast,
  inverseOnSurface = inverseOnSurfaceLightHighContrast,
  inversePrimary = inversePrimaryLightHighContrast,
  surfaceDim = surfaceDimLightHighContrast,
  surfaceBright = surfaceBrightLightHighContrast,
  surfaceContainerLowest = surfaceContainerLowestLightHighContrast,
  surfaceContainerLow = surfaceContainerLowLightHighContrast,
  surfaceContainer = surfaceContainerLightHighContrast,
  surfaceContainerHigh = surfaceContainerHighLightHighContrast,
  surfaceContainerHighest = surfaceContainerHighestLightHighContrast,
)

private val mediumContrastDarkColorScheme = darkColorScheme(
  primary = primaryDarkMediumContrast,
  onPrimary = onPrimaryDarkMediumContrast,
  primaryContainer = primaryContainerDarkMediumContrast,
  onPrimaryContainer = onPrimaryContainerDarkMediumContrast,
  secondary = secondaryDarkMediumContrast,
  onSecondary = onSecondaryDarkMediumContrast,
  secondaryContainer = secondaryContainerDarkMediumContrast,
  onSecondaryContainer = onSecondaryContainerDarkMediumContrast,
  tertiary = tertiaryDarkMediumContrast,
  onTertiary = onTertiaryDarkMediumContrast,
  tertiaryContainer = tertiaryContainerDarkMediumContrast,
  onTertiaryContainer = onTertiaryContainerDarkMediumContrast,
  error = errorDarkMediumContrast,
  onError = onErrorDarkMediumContrast,
  errorContainer = errorContainerDarkMediumContrast,
  onErrorContainer = onErrorContainerDarkMediumContrast,
  background = backgroundDarkMediumContrast,
  onBackground = onBackgroundDarkMediumContrast,
  surface = surfaceDarkMediumContrast,
  onSurface = onSurfaceDarkMediumContrast,
  surfaceVariant = surfaceVariantDarkMediumContrast,
  onSurfaceVariant = onSurfaceVariantDarkMediumContrast,
  outline = outlineDarkMediumContrast,
  outlineVariant = outlineVariantDarkMediumContrast,
  scrim = scrimDarkMediumContrast,
  inverseSurface = inverseSurfaceDarkMediumContrast,
  inverseOnSurface = inverseOnSurfaceDarkMediumContrast,
  inversePrimary = inversePrimaryDarkMediumContrast,
  surfaceDim = surfaceDimDarkMediumContrast,
  surfaceBright = surfaceBrightDarkMediumContrast,
  surfaceContainerLowest = surfaceContainerLowestDarkMediumContrast,
  surfaceContainerLow = surfaceContainerLowDarkMediumContrast,
  surfaceContainer = surfaceContainerDarkMediumContrast,
  surfaceContainerHigh = surfaceContainerHighDarkMediumContrast,
  surfaceContainerHighest = surfaceContainerHighestDarkMediumContrast,
)

private val highContrastDarkColorScheme = darkColorScheme(
  primary = primaryDarkHighContrast,
  onPrimary = onPrimaryDarkHighContrast,
  primaryContainer = primaryContainerDarkHighContrast,
  onPrimaryContainer = onPrimaryContainerDarkHighContrast,
  secondary = secondaryDarkHighContrast,
  onSecondary = onSecondaryDarkHighContrast,
  secondaryContainer = secondaryContainerDarkHighContrast,
  onSecondaryContainer = onSecondaryContainerDarkHighContrast,
  tertiary = tertiaryDarkHighContrast,
  onTertiary = onTertiaryDarkHighContrast,
  tertiaryContainer = tertiaryContainerDarkHighContrast,
  onTertiaryContainer = onTertiaryContainerDarkHighContrast,
  error = errorDarkHighContrast,
  onError = onErrorDarkHighContrast,
  errorContainer = errorContainerDarkHighContrast,
  onErrorContainer = onErrorContainerDarkHighContrast,
  background = backgroundDarkHighContrast,
  onBackground = onBackgroundDarkHighContrast,
  surface = surfaceDarkHighContrast,
  onSurface = onSurfaceDarkHighContrast,
  surfaceVariant = surfaceVariantDarkHighContrast,
  onSurfaceVariant = onSurfaceVariantDarkHighContrast,
  outline = outlineDarkHighContrast,
  outlineVariant = outlineVariantDarkHighContrast,
  scrim = scrimDarkHighContrast,
  inverseSurface = inverseSurfaceDarkHighContrast,
  inverseOnSurface = inverseOnSurfaceDarkHighContrast,
  inversePrimary = inversePrimaryDarkHighContrast,
  surfaceDim = surfaceDimDarkHighContrast,
  surfaceBright = surfaceBrightDarkHighContrast,
  surfaceContainerLowest = surfaceContainerLowestDarkHighContrast,
  surfaceContainerLow = surfaceContainerLowDarkHighContrast,
  surfaceContainer = surfaceContainerDarkHighContrast,
  surfaceContainerHigh = surfaceContainerHighDarkHighContrast,
  surfaceContainerHighest = surfaceContainerHighestDarkHighContrast,
)

@Immutable
data class ColorFamily(
  val color: Color,
  val onColor: Color,
  val colorContainer: Color,
  val onColorContainer: Color
)

val unspecified_scheme = ColorFamily(
  Color.Unspecified, Color.Unspecified, Color.Unspecified, Color.Unspecified
)

@Composable
fun AppTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  content: @Composable() () -> Unit
) {
  val colorScheme = when {
    darkTheme -> darkScheme
    else -> lightScheme
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    content = content
  )
}

