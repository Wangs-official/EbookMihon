package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.components.eink.EinkGroupHeader

@Composable
fun PreferenceGroupHeader(title: String, highlighted: Boolean = false) {
    EinkGroupHeader(
        title = title,
        modifier = Modifier
            .highlightBackground(highlighted)
            .padding(start = PrefsHorizontalPadding, end = PrefsHorizontalPadding, top = 8.dp),
    )
}
