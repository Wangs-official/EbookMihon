package tachiyomi.presentation.core.theme

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * False when the user turned UI animations off, so screens and overlays switch instantly.
 */
val LocalUiAnimationsEnabled = staticCompositionLocalOf { true }

val NoContentTransform = ContentTransform(EnterTransition.None, ExitTransition.None, sizeTransform = null)
