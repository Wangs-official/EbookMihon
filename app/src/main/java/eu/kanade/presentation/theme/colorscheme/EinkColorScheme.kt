package eu.kanade.presentation.theme.colorscheme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Black on white only, as e-ink panels ghost on mid tones and colors. Ignores dark mode on purpose.
 */
internal object EinkColorScheme {

    private val ink = Color(0xFF111111)
    private val paper = Color(0xFFFFFFFF)
    private val textSecondary = Color(0xFF555555)
    private val borderDisabled = Color(0xFF9A9A9A)
    private val fillSubtle = Color(0xFFECECEC)

    val scheme: ColorScheme = lightColorScheme(
        primary = ink,
        onPrimary = paper,
        primaryContainer = ink,
        onPrimaryContainer = paper,
        inversePrimary = paper,
        secondary = ink,
        onSecondary = paper,
        secondaryContainer = fillSubtle,
        onSecondaryContainer = ink,
        tertiary = ink,
        onTertiary = paper,
        tertiaryContainer = ink,
        onTertiaryContainer = paper,
        background = paper,
        onBackground = ink,
        surface = paper,
        onSurface = ink,
        surfaceVariant = paper,
        onSurfaceVariant = textSecondary,
        // Tonal elevation would tint surfaces grey
        surfaceTint = paper,
        inverseSurface = ink,
        inverseOnSurface = paper,
        error = ink,
        onError = paper,
        errorContainer = paper,
        onErrorContainer = ink,
        outline = ink,
        outlineVariant = borderDisabled,
        // Dialog scrims are drawn translucent, which would leave a grey overlay
        scrim = paper,
        surfaceBright = paper,
        surfaceDim = paper,
        surfaceContainer = paper,
        surfaceContainerHigh = paper,
        surfaceContainerHighest = paper,
        surfaceContainerLow = paper,
        surfaceContainerLowest = paper,
    )
}
