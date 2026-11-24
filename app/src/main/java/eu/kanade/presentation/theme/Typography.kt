package eu.kanade.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

/**
 * Titles in serif, the rest in sans-serif. Uses the system families, which resolve to Noto Serif CJK and
 * Noto Sans CJK for Chinese, so the fonts don't have to be bundled.
 */
internal val AppTypography: Typography = Typography().run {
    fun TextStyle.serif() = copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
    fun TextStyle.sans() = copy(fontFamily = FontFamily.SansSerif)
    copy(
        displayLarge = displayLarge.serif(),
        displayMedium = displayMedium.serif(),
        displaySmall = displaySmall.serif(),
        headlineLarge = headlineLarge.serif(),
        headlineMedium = headlineMedium.serif(),
        headlineSmall = headlineSmall.serif(),
        titleLarge = titleLarge.serif(),
        titleMedium = titleMedium.sans(),
        titleSmall = titleSmall.sans(),
        bodyLarge = bodyLarge.sans(),
        bodyMedium = bodyMedium.sans(),
        bodySmall = bodySmall.sans(),
        labelLarge = labelLarge.sans(),
        labelMedium = labelMedium.sans(),
        labelSmall = labelSmall.sans(),
    )
}
