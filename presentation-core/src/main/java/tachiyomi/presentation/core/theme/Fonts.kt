package tachiyomi.presentation.core.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import tachiyomi.presentation.core.R

/**
 * Noto Serif SC Bold, subset to the UI strings' characters by scripts/subset-title-font.py, as the system serif
 * is missing or poor on many e-readers. Other characters fall back to the system font.
 */
val TitleFontFamily = FontFamily(Font(R.font.noto_serif_sc_bold, FontWeight.Bold))
