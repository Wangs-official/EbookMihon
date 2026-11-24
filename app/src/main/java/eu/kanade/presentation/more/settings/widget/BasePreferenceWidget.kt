package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.presentation.more.settings.LocalPreferenceHighlighted
import eu.kanade.presentation.more.settings.LocalPreferenceMinHeight
import kotlinx.coroutines.delay
import tachiyomi.presentation.core.theme.disabledContent
import kotlin.time.Duration.Companion.seconds

@Composable
internal fun BasePreferenceWidget(
    modifier: Modifier = Modifier,
    title: String? = null,
    subcomponent: @Composable (ColumnScope.() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    widget: @Composable (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val highlighted = LocalPreferenceHighlighted.current
    val minHeight = LocalPreferenceMinHeight.current
    CompositionLocalProvider(LocalContentColor provides if (enabled) colors.onSurface else colors.disabledContent) {
        Column(
            modifier = modifier
                .highlightBackground(highlighted)
                .clickable(enabled = enabled && onClick != null, onClick = { onClick?.invoke() })
                .fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .sizeIn(minHeight = minHeight)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier.padding(start = PrefsHorizontalPadding),
                        content = { icon() },
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = PrefsVerticalPadding),
                ) {
                    if (!title.isNullOrBlank()) {
                        Text(
                            modifier = Modifier.padding(horizontal = PrefsHorizontalPadding),
                            text = title,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 2,
                            fontSize = TitleFontSize,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    subcomponent?.invoke(this)
                }
                if (widget != null) {
                    Box(
                        modifier = Modifier.padding(end = PrefsHorizontalPadding),
                        content = { widget() },
                    )
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = PrefsHorizontalPadding),
                thickness = 1.dp,
                color = colors.onSurface,
            )
        }
    }
}

/**
 * Marks the row a settings search led to for a few seconds, with a flat fill as e-ink can't show a blink.
 */
@Composable
internal fun Modifier.highlightBackground(highlighted: Boolean): Modifier {
    var highlightFlag by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (highlighted) {
            highlightFlag = true
            delay(3.seconds)
            highlightFlag = false
        }
    }
    return if (highlightFlag) this.background(MaterialTheme.colorScheme.secondaryContainer) else this
}

internal val TrailingWidgetBuffer = 16.dp
internal val PrefsHorizontalPadding = 16.dp
internal val PrefsVerticalPadding = 12.dp
internal val TitleFontSize = 15.sp
