package eu.kanade.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mihon.app.di.appGraph
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ArrowBack
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.eink.EinkIconButton
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.TitleFontFamily
import tachiyomi.presentation.core.util.collectAsState

/**
 * The page title row: back button for secondary pages, serif title, status and action buttons.
 * Top-level pages pass a null [navigateUp] and get the larger title.
 */
@Composable
fun EinkTitleRow(
    title: String,
    modifier: Modifier = Modifier,
    navigateUp: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    EinkTitleRow(
        modifier = modifier,
        navigateUp = navigateUp,
        actions = actions,
        title = {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
        },
    )
}

@Composable
fun EinkTitleRow(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigateUp: (() -> Unit)? = null,
    navigationIcon: ImageVector? = null,
    navigationDescription: String? = null,
    showStatus: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val context = LocalContext.current
    val statusAtEnd by remember { context.appGraph.uiPreferences.statusIndicatorAtEnd }.collectAsState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        navigateUp?.let {
            EinkIconButton(
                icon = navigationIcon ?: MaterialSymbols.AutoMirroredRounded.ArrowBack,
                contentDescription = navigationDescription ?: stringResource(MR.strings.action_bar_up_description),
                onClick = it,
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            ProvideTextStyle(
                centeredTextStyle(fontSize = if (navigateUp == null) 38.sp else 30.sp).copy(
                    fontFamily = TitleFontFamily,
                    fontWeight = FontWeight.Bold,
                ),
                content = title,
            )
        }
        if (showStatus && !statusAtEnd) StatusIndicator()
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = actions,
        )
        if (showStatus && statusAtEnd) StatusIndicator()
    }
}

/**
 * A single line style whose glyphs sit in the middle of the line box, so texts of different fonts line up
 * with each other and with icons in a row.
 */
fun centeredTextStyle(fontSize: TextUnit): TextStyle = TextStyle(
    fontSize = fontSize,
    lineHeight = fontSize,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both,
    ),
)
