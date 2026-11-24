package tachiyomi.presentation.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

val ColorScheme.active: Color
    @Composable
    get() {
        return if (isSystemInDarkTheme()) Color(255, 235, 59) else Color(255, 193, 7)
    }

/**
 * Opaque text color for read and disabled items, as e-ink can't show translucency. Gives #767676 on the e-ink
 * scheme's #111111 on white.
 */
val ColorScheme.disabledContent: Color
    get() = lerp(onSurface, surface, 0.4244f)
