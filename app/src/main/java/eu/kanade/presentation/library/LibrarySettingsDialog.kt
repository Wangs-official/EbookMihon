package eu.kanade.presentation.library

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.presentation.components.EinkTitleRow
import eu.kanade.tachiyomi.ui.library.LibrarySettingsViewModel
import eu.kanade.tachiyomi.util.system.isReleaseBuildType
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Add
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.Remove
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.TriState
import tachiyomi.domain.category.model.Category
import tachiyomi.domain.library.model.LibraryDisplayMode
import tachiyomi.domain.library.model.LibrarySort
import tachiyomi.domain.library.model.sort
import tachiyomi.domain.library.service.LibraryPreferences
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.eink.EinkChip
import tachiyomi.presentation.core.components.eink.EinkGroupHeader
import tachiyomi.presentation.core.components.eink.EinkIconButton
import tachiyomi.presentation.core.components.eink.EinkRow
import tachiyomi.presentation.core.components.eink.EinkSegmented
import tachiyomi.presentation.core.components.eink.EinkStrokeWidth
import tachiyomi.presentation.core.components.eink.EinkSwitchRow
import tachiyomi.presentation.core.components.eink.einkVerticalScroll
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState

/**
 * Filter, sort and display options of the library, as a full page with tabs rather than a sheet.
 */
@Composable
fun LibrarySettingsDialog(
    onDismissRequest: () -> Unit,
    viewModel: LibrarySettingsViewModel,
    category: Category?,
) {
    BackHandler(onBack = onDismissRequest)
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(start = 32.dp, end = 32.dp, top = 20.dp),
    ) {
        EinkTitleRow(
            title = {
                Text(stringResource(MR.strings.library_settings))
            },
            navigateUp = onDismissRequest,
            navigationIcon = MaterialSymbols.Rounded.Close,
        )
        Row(
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(MR.strings.action_filter, MR.strings.action_sort, MR.strings.action_display)
                .forEachIndexed { index, titleRes ->
                    EinkChip(text = stringResource(titleRes), selected = tab == index, onClick = { tab = index })
                }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .einkVerticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
        ) {
            when (tab) {
                0 -> FilterPage(viewModel)
                1 -> SortPage(category, viewModel)
                2 -> DisplayPage(viewModel)
            }
        }
    }
}

@Composable
private fun TriStateRow(
    label: String,
    preference: Preference<TriState>,
    enabled: Boolean = true,
    forced: TriState? = null,
) {
    val state by preference.collectAsState()
    EinkRow(title = label, enabled = enabled) {
        EinkSegmented(
            options = listOf(
                stringResource(MR.strings.filter_any),
                stringResource(MR.strings.filter_only),
                stringResource(MR.strings.filter_exclude),
            ),
            selectedIndex = (forced ?: state).ordinal,
            onSelect = { preference.set(TriState.entries[it]) },
            enabled = enabled,
        )
    }
}

@Composable
private fun ColumnScope.FilterPage(viewModel: LibrarySettingsViewModel) {
    val prefs = viewModel.libraryPreferences
    val downloadedOnly by viewModel.preferences.downloadedOnly.collectAsState()
    val autoUpdateMangaRestrictions by prefs.autoUpdateMangaRestrictions.collectAsState()

    EinkGroupHeader(stringResource(MR.strings.library_filter_by_state))
    TriStateRow(
        label = stringResource(MR.strings.label_downloaded),
        preference = prefs.filterDownloaded,
        enabled = !downloadedOnly,
        forced = TriState.ENABLED_IS.takeIf { downloadedOnly },
    )
    TriStateRow(stringResource(MR.strings.action_filter_unread), prefs.filterUnread)
    TriStateRow(stringResource(MR.strings.label_started), prefs.filterStarted)
    TriStateRow(stringResource(MR.strings.action_filter_bookmarked), prefs.filterBookmarked)
    TriStateRow(stringResource(MR.strings.completed), prefs.filterCompleted)
    if (!isReleaseBuildType && LibraryPreferences.MANGA_OUTSIDE_RELEASE_PERIOD in autoUpdateMangaRestrictions) {
        TriStateRow(stringResource(MR.strings.action_filter_interval_custom), prefs.filterIntervalCustom)
    }

    val trackers by viewModel.trackersFlow.collectAsState(emptyList())
    when (trackers.size) {
        0 -> {}
        1 -> TriStateRow(
            stringResource(MR.strings.action_filter_tracked),
            prefs.filterTracking(trackers[0].id.toInt()),
        )
        else -> {
            EinkGroupHeader(stringResource(MR.strings.action_filter_tracked), Modifier.padding(top = 10.dp))
            trackers.forEach { TriStateRow(it.name, prefs.filterTracking(it.id.toInt())) }
        }
    }
    Text(
        text = stringResource(MR.strings.library_filter_hint),
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 12.dp),
    )
}

@Composable
private fun ColumnScope.SortPage(category: Category?, viewModel: LibrarySettingsViewModel) {
    val trackers by viewModel.trackersFlow.collectAsState(emptyList())
    val sortingMode = category.sort.type
    val sortDescending = !category.sort.isAscending
    val options = remember(trackers.isEmpty()) {
        listOfNotNull(
            MR.strings.action_sort_alpha to LibrarySort.Type.Alphabetical,
            MR.strings.action_sort_last_read to LibrarySort.Type.LastRead,
            MR.strings.action_sort_last_manga_update to LibrarySort.Type.LastUpdate,
            MR.strings.action_sort_unread_count to LibrarySort.Type.UnreadCount,
            MR.strings.action_sort_total to LibrarySort.Type.TotalChapters,
            MR.strings.action_sort_latest_chapter to LibrarySort.Type.LatestChapter,
            MR.strings.action_sort_chapter_fetch_date to LibrarySort.Type.ChapterFetchDate,
            MR.strings.action_sort_date_added to LibrarySort.Type.DateAdded,
            (MR.strings.action_sort_tracker_score to LibrarySort.Type.TrackerMean).takeIf { trackers.isNotEmpty() },
            MR.strings.action_sort_random to LibrarySort.Type.Random,
        )
    }

    EinkGroupHeader(stringResource(MR.strings.library_sort_hint))
    options.forEach { (titleRes, mode) ->
        val selected = sortingMode == mode
        val direction = when {
            mode == LibrarySort.Type.Random -> LibrarySort.Direction.Ascending
            selected -> if (sortDescending) LibrarySort.Direction.Ascending else LibrarySort.Direction.Descending
            sortDescending -> LibrarySort.Direction.Descending
            else -> LibrarySort.Direction.Ascending
        }
        SortRow(
            label = stringResource(titleRes),
            selected = selected,
            directionLabel = when {
                !selected || mode == LibrarySort.Type.Random -> null
                sortDescending -> stringResource(MR.strings.sort_descending)
                else -> stringResource(MR.strings.sort_ascending)
            },
            onClick = { viewModel.setSort(category, mode, direction) },
        )
    }
}

@Composable
private fun SortRow(label: String, selected: Boolean, directionLabel: String?, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .border(EinkStrokeWidth, colors.onSurface, CircleShape)
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(if (selected) colors.onSurface else colors.surface),
            )
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            directionLabel?.let { Text(text = it, fontSize = 13.sp, fontWeight = FontWeight.Medium) }
        }
        HorizontalDivider(thickness = 1.dp, color = colors.onSurface)
    }
}

private val displayModes = listOf(
    MR.strings.action_display_grid to LibraryDisplayMode.CompactGrid,
    MR.strings.action_display_comfortable_grid to LibraryDisplayMode.ComfortableGrid,
    MR.strings.action_display_cover_only_grid to LibraryDisplayMode.CoverOnlyGrid,
    MR.strings.action_display_list to LibraryDisplayMode.List,
)

@Composable
private fun ColumnScope.DisplayPage(viewModel: LibrarySettingsViewModel) {
    val prefs = viewModel.libraryPreferences
    val displayMode by prefs.displayMode.collectAsState()

    EinkGroupHeader(stringResource(MR.strings.action_display_mode))
    Box(modifier = Modifier.padding(vertical = 12.dp)) {
        EinkSegmented(
            options = displayModes.map { stringResource(it.first) },
            selectedIndex = displayModes.indexOfFirst { it.second == displayMode },
            onSelect = { viewModel.setDisplayMode(displayModes[it].second) },
        )
    }
    if (displayMode != LibraryDisplayMode.List) {
        val columns by prefs.portraitColumns.collectAsState()
        EinkRow(title = stringResource(MR.strings.pref_library_columns)) {
            EinkIconButton(
                icon = MaterialSymbols.Rounded.Remove,
                contentDescription = stringResource(MR.strings.library_columns_fewer),
                onClick = { prefs.portraitColumns.set((columns - 1).coerceAtLeast(0)) },
                enabled = columns > 0,
                small = true,
            )
            Text(
                text = if (columns > 0) columns.toString() else stringResource(MR.strings.label_auto),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
            EinkIconButton(
                icon = MaterialSymbols.Rounded.Add,
                contentDescription = stringResource(MR.strings.library_columns_more),
                onClick = { prefs.portraitColumns.set((columns + 1).coerceAtMost(6)) },
                enabled = columns < 6,
                small = true,
            )
        }
    }

    EinkGroupHeader(stringResource(MR.strings.overlay_header), Modifier.padding(top = 10.dp))
    SwitchRow(stringResource(MR.strings.action_display_download_badge), prefs.downloadBadge)
    SwitchRow(stringResource(MR.strings.action_display_show_continue_reading_button), prefs.showContinueReadingButton)
    SwitchRow(stringResource(MR.strings.action_display_show_tabs), prefs.categoryTabs)
    SwitchRow(stringResource(MR.strings.action_display_show_number_of_items), prefs.categoryNumberOfItems)
}

@Composable
private fun SwitchRow(label: String, preference: Preference<Boolean>) {
    val checked by preference.collectAsState()
    EinkSwitchRow(title = label, checked = checked, onCheckedChange = preference::set)
}
