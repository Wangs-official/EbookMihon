package tachiyomi.presentation.core.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Newspaper
import tachiyomi.presentation.core.components.eink.EinkPillButton
import tachiyomi.presentation.core.components.eink.einkVerticalScroll
import tachiyomi.presentation.core.theme.TitleFontFamily

/**
 * A full page with an icon, a serif heading, a description, free content and pill buttons at the bottom: the
 * accept button filled, the reject button outlined beside it. [header] replaces the icon, e.g. with step marks.
 */
@Composable
fun InfoScreen(
    icon: ImageVector,
    headingText: String,
    subtitleText: String,
    acceptText: String,
    onAcceptClick: () -> Unit,
    canAccept: Boolean = true,
    rejectText: String? = null,
    onRejectClick: (() -> Unit)? = null,
    rejectAction: (@Composable RowScope.() -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .einkVerticalScroll(rememberScrollState())
                .padding(start = 40.dp, end = 40.dp, top = 40.dp),
        ) {
            if (header != null) {
                header()
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.onSurface,
                    modifier = Modifier.size(48.dp),
                )
            }
            Text(
                text = headingText,
                fontFamily = TitleFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                lineHeight = 42.sp,
                modifier = Modifier.padding(top = 24.dp),
            )
            Text(
                text = subtitleText,
                fontSize = 15.sp,
                lineHeight = 25.sp,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp, bottom = 12.dp),
            )
            content()
        }
        Column(
            modifier = Modifier.padding(horizontal = 40.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (rejectText != null && onRejectClick != null) {
                    EinkPillButton(
                        text = rejectText,
                        onClick = onRejectClick,
                        modifier = Modifier.weight(1f),
                    )
                }
                EinkPillButton(
                    text = acceptText,
                    onClick = onAcceptClick,
                    primary = true,
                    enabled = canAccept,
                    modifier = Modifier.weight(1f),
                )
            }
            if (rejectAction != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), content = rejectAction)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun InfoScaffoldPreview() {
    InfoScreen(
        icon = MaterialSymbols.Rounded.Newspaper,
        headingText = "Heading",
        subtitleText = "Subtitle",
        acceptText = "Accept",
        onAcceptClick = {},
        rejectText = "Reject",
        onRejectClick = {},
    ) {
        Text("Hello world")
    }
}
