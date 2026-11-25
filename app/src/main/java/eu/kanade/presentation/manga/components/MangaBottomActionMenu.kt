package eu.kanade.presentation.manga.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mihon.icons.custommaterialsymbols.CustomMaterialSymbols
import mihon.icons.custommaterialsymbols.rounded.DonePrevious
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.BookmarkAdd
import mihon.icons.materialsymbols.rounded.BookmarkRemove
import mihon.icons.materialsymbols.rounded.Delete
import mihon.icons.materialsymbols.rounded.DoneAll
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.RemoveDone
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.eink.EinkStrokeWidth
import tachiyomi.presentation.core.i18n.stringResource

/**
 * The actions for the selected chapters, each with its label, in equal columns along the bottom.
 */
@Composable
fun MangaBottomActionMenu(
    visible: Boolean,
    modifier: Modifier = Modifier,
    onBookmarkClicked: (() -> Unit)? = null,
    onRemoveBookmarkClicked: (() -> Unit)? = null,
    onMarkAsReadClicked: (() -> Unit)? = null,
    onMarkAsUnreadClicked: (() -> Unit)? = null,
    onMarkPreviousAsReadClicked: (() -> Unit)? = null,
    onDownloadClicked: (() -> Unit)? = null,
    onDeleteClicked: (() -> Unit)? = null,
) {
    if (!visible) return
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier.background(colors.surface)) {
        HorizontalDivider(thickness = EinkStrokeWidth, color = colors.onSurface)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 10.dp),
        ) {
            onBookmarkClicked?.let {
                Action(stringResource(MR.strings.action_bookmark), MaterialSymbols.Rounded.BookmarkAdd, it)
            }
            onRemoveBookmarkClicked?.let {
                Action(stringResource(MR.strings.action_remove_bookmark), MaterialSymbols.Rounded.BookmarkRemove, it)
            }
            onMarkAsReadClicked?.let {
                Action(stringResource(MR.strings.action_mark_as_read), MaterialSymbols.Rounded.DoneAll, it)
            }
            onMarkAsUnreadClicked?.let {
                Action(stringResource(MR.strings.action_mark_as_unread), MaterialSymbols.Rounded.RemoveDone, it)
            }
            onMarkPreviousAsReadClicked?.let {
                Action(
                    stringResource(MR.strings.action_mark_previous_as_read),
                    CustomMaterialSymbols.Rounded.DonePrevious,
                    it,
                )
            }
            onDownloadClicked?.let {
                Action(stringResource(MR.strings.action_download), MaterialSymbols.Rounded.Download, it)
            }
            onDeleteClicked?.let {
                Action(stringResource(MR.strings.action_delete), MaterialSymbols.Rounded.Delete, it)
            }
        }
    }
}

@Composable
private fun RowScope.Action(title: String, icon: ImageVector, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .weight(1f)
            .height(64.dp)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(22.dp))
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            textAlign = TextAlign.Center,
            lineHeight = 14.sp,
        )
    }
}
