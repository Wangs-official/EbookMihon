package eu.kanade.presentation.track

import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.icerock.moko.resources.StringResource
import eu.kanade.presentation.theme.TachiyomiPreviewTheme
import eu.kanade.presentation.track.components.TrackLogoIcon
import eu.kanade.tachiyomi.data.track.Tracker
import eu.kanade.tachiyomi.ui.manga.track.TrackItem
import eu.kanade.tachiyomi.util.lang.toJavaLocalDate
import eu.kanade.tachiyomi.util.system.copyToClipboard
import kotlinx.datetime.toJavaLocalDate
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.MoreVert
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.eink.EinkDropdownMenu
import tachiyomi.presentation.core.components.eink.EinkGroupHeader
import tachiyomi.presentation.core.components.eink.EinkIconButton
import tachiyomi.presentation.core.components.eink.EinkMenuItem
import tachiyomi.presentation.core.components.eink.EinkNavRow
import tachiyomi.presentation.core.components.eink.EinkPillButton
import tachiyomi.presentation.core.components.eink.einkVerticalScroll
import tachiyomi.presentation.core.i18n.stringResource
import java.time.format.DateTimeFormatter

@Composable
fun TrackInfoDialogHome(
    trackItems: List<TrackItem>,
    dateFormat: DateTimeFormatter,
    onStatusClick: (TrackItem) -> Unit,
    onChapterClick: (TrackItem) -> Unit,
    onScoreClick: (TrackItem) -> Unit,
    onStartDateEdit: (TrackItem) -> Unit,
    onEndDateEdit: (TrackItem) -> Unit,
    onNewSearch: (TrackItem) -> Unit,
    onOpenInBrowser: (TrackItem) -> Unit,
    onRemoved: (TrackItem) -> Unit,
    onCopyLink: (TrackItem) -> Unit,
    onTogglePrivate: (TrackItem) -> Unit,
) {
    val (bound, unbound) = trackItems.partition { it.track != null }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .einkVerticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp, vertical = 8.dp),
    ) {
        bound.forEach { item ->
            val track = item.track!!
            val supportsScoring = item.tracker.getScoreList().isNotEmpty()
            val supportsReadingDates = item.tracker.supportsReadingDates
            val supportsPrivate = item.tracker.supportsPrivateTracking
            TrackInfoItem(
                title = track.title,
                tracker = item.tracker,
                status = item.tracker.getStatus(track.status),
                onStatusClick = { onStatusClick(item) },
                chapters = "${track.lastChapterRead.toInt()}".let {
                    val totalChapters = track.totalChapters
                    if (totalChapters > 0) {
                        // Add known total chapter count
                        "$it / $totalChapters"
                    } else {
                        it
                    }
                },
                onChaptersClick = { onChapterClick(item) },
                score = item.tracker.displayScore(track).takeIf { supportsScoring && track.score != 0.0 },
                onScoreClick = { onScoreClick(item) }.takeIf { supportsScoring },
                startDate = remember(track.startDate) {
                    track.startDate?.let { dateFormat.format(it.toJavaLocalDate()) }
                },
                endDate = remember(track.finishDate) {
                    track.finishDate?.let { dateFormat.format(it.toJavaLocalDate()) }
                },
                onStartDateClick = { onStartDateEdit(item) }.takeIf { supportsReadingDates },
                onEndDateClick = { onEndDateEdit(item) }.takeIf { supportsReadingDates },
                onNewSearch = { onNewSearch(item) },
                onOpenInBrowser = { onOpenInBrowser(item) },
                onRemoved = { onRemoved(item) },
                onCopyLink = { onCopyLink(item) },
                private = track.private,
                onTogglePrivate = { onTogglePrivate(item) }.takeIf { supportsPrivate },
            )
        }
        if (unbound.isNotEmpty()) {
            if (bound.isNotEmpty()) {
                EinkGroupHeader(stringResource(MR.strings.track_other_services), Modifier.padding(top = 8.dp))
            }
            unbound.forEach { item ->
                TrackInfoItemEmpty(tracker = item.tracker, onNewSearch = { onNewSearch(item) })
            }
        }
    }
}

@Composable
private fun TrackInfoItem(
    title: String,
    tracker: Tracker,
    status: StringResource?,
    onStatusClick: () -> Unit,
    chapters: String,
    onChaptersClick: () -> Unit,
    score: String?,
    onScoreClick: (() -> Unit)?,
    startDate: String?,
    endDate: String?,
    onStartDateClick: (() -> Unit)?,
    onEndDateClick: (() -> Unit)?,
    onNewSearch: () -> Unit,
    onOpenInBrowser: () -> Unit,
    onRemoved: () -> Unit,
    onCopyLink: () -> Unit,
    private: Boolean,
    onTogglePrivate: (() -> Unit)?,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val notSet = stringResource(MR.strings.track_not_set)
    Column {
        EinkGroupHeader(tracker.name)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .combinedClickable(
                    onClick = onNewSearch,
                    onLongClick = { context.copyToClipboard(title, title) },
                )
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TrackLogoIcon(tracker = tracker, onClick = onOpenInBrowser, onLongClick = onCopyLink)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (private) {
                    Text(
                        text = stringResource(MR.strings.tracked_privately),
                        fontSize = 12.sp,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            TrackInfoItemMenu(
                onCopyLink = onCopyLink,
                private = private,
                onTogglePrivate = onTogglePrivate,
            )
        }
        HorizontalDivider(thickness = 1.dp, color = colors.onSurface)
        EinkNavRow(
            title = stringResource(MR.strings.status),
            value = status?.let { stringResource(it) } ?: notSet,
            onClick = onStatusClick,
            minHeight = RowHeight,
        )
        EinkNavRow(
            title = stringResource(MR.strings.chapters),
            value = chapters,
            onClick = onChaptersClick,
            minHeight = RowHeight,
        )
        if (onScoreClick != null) {
            EinkNavRow(
                title = stringResource(MR.strings.score),
                value = score ?: notSet,
                onClick = onScoreClick,
                minHeight = RowHeight,
            )
        }
        if (onStartDateClick != null && onEndDateClick != null) {
            EinkNavRow(
                title = stringResource(MR.strings.track_started_reading_date),
                value = startDate ?: notSet,
                onClick = onStartDateClick,
                minHeight = RowHeight,
            )
            EinkNavRow(
                title = stringResource(MR.strings.track_finished_reading_date),
                value = endDate ?: notSet,
                onClick = onEndDateClick,
                minHeight = RowHeight,
            )
        }
        Row(
            modifier = Modifier.padding(top = 14.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            EinkPillButton(
                text = stringResource(MR.strings.action_open_in_browser),
                onClick = onOpenInBrowser,
                height = 44.dp,
            )
            EinkPillButton(
                text = stringResource(MR.strings.action_remove),
                onClick = onRemoved,
                height = 44.dp,
            )
        }
    }
}

@Composable
private fun TrackInfoItemEmpty(
    tracker: Tracker,
    onNewSearch: () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .clickable(onClick = onNewSearch)
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TrackLogoIcon(tracker)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = tracker.name, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text(
                    text = stringResource(MR.strings.track_not_linked),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            EinkPillButton(
                text = stringResource(MR.strings.action_add),
                onClick = onNewSearch,
                height = 34.dp,
            )
        }
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.onSurface)
    }
}

private val RowHeight = 50.dp

@Composable
private fun TrackInfoItemMenu(
    onCopyLink: () -> Unit,
    private: Boolean,
    onTogglePrivate: (() -> Unit)?,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        EinkIconButton(
            icon = MaterialSymbols.Rounded.MoreVert,
            contentDescription = stringResource(MR.strings.label_more),
            onClick = { expanded = true },
            small = true,
        )
        EinkDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            EinkMenuItem(
                text = stringResource(MR.strings.action_copy_link),
                onClick = {
                    onCopyLink()
                    expanded = false
                },
            )
            if (onTogglePrivate != null) {
                EinkMenuItem(
                    text = stringResource(
                        if (private) MR.strings.action_toggle_private_off else MR.strings.action_toggle_private_on,
                    ),
                    onClick = {
                        onTogglePrivate()
                        expanded = false
                    },
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun TrackInfoDialogHomePreviews(
    @PreviewParameter(TrackInfoDialogHomePreviewProvider::class)
    content: @Composable () -> Unit,
) {
    TachiyomiPreviewTheme {
        Surface {
            content()
        }
    }
}
