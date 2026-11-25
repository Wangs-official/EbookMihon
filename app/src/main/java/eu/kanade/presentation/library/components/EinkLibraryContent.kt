package eu.kanade.presentation.library.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import eu.kanade.presentation.category.visualName
import eu.kanade.presentation.components.DownloadDropdownMenu
import eu.kanade.presentation.components.EinkTitleRow
import eu.kanade.presentation.manga.DownloadAction
import eu.kanade.presentation.manga.components.coverColorFilter
import eu.kanade.tachiyomi.ui.library.LibraryItem
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.Label
import mihon.icons.materialsymbols.rounded.Check
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.Delete
import mihon.icons.materialsymbols.rounded.DoneAll
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.FilterList
import mihon.icons.materialsymbols.rounded.MoreVert
import mihon.icons.materialsymbols.rounded.Refresh
import mihon.icons.materialsymbols.rounded.RemoveDone
import mihon.icons.materialsymbols.rounded.Search
import mihon.icons.materialsymbols.rounded.SwapCalls
import mihon.icons.materialsymbols.roundedfilled.PlayArrow
import tachiyomi.domain.category.model.Category
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.domain.manga.model.MangaCover
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.eink.EinkChip
import tachiyomi.presentation.core.components.eink.EinkDropdownMenu
import tachiyomi.presentation.core.components.eink.EinkIconButton
import tachiyomi.presentation.core.components.eink.EinkMenuItem
import tachiyomi.presentation.core.components.eink.EinkNavRow
import tachiyomi.presentation.core.components.eink.EinkPagerBar
import tachiyomi.presentation.core.components.eink.EinkPillButton
import tachiyomi.presentation.core.components.eink.EinkStrokeWidth
import tachiyomi.presentation.core.components.eink.pageSwipe
import tachiyomi.presentation.core.components.eink.rememberPagination
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource

/**
 * Actions offered while entries are selected.
 */
class LibrarySelectionActions(
    val onChangeCategory: () -> Unit,
    val onMarkRead: () -> Unit,
    val onMarkUnread: () -> Unit,
    val onDownload: ((DownloadAction) -> Unit)?,
    val onDelete: () -> Unit,
    val onMigrate: () -> Unit,
)

/**
 * The paged library: header with search and category chips, a cover grid or text list, and the page bar.
 */
@Composable
fun EinkLibraryContent(
    categories: List<Category>,
    currentCategoryIndex: Int,
    onSelectCategory: (Int) -> Unit,
    getItemCount: (Category) -> Int?,
    items: List<LibraryItem>,
    showCovers: Boolean,
    columnsOverride: Int,
    paged: Boolean,
    selection: Set<Long>,
    searchQuery: String?,
    onSearchQueryChange: (String?) -> Unit,
    onGlobalSearchClicked: () -> Unit,
    onClickFilter: () -> Unit,
    onClickRefresh: () -> Unit,
    onClickGlobalUpdate: () -> Unit,
    onClickOpenRandomManga: () -> Unit,
    onClickManga: (LibraryManga) -> Unit,
    onLongClickManga: (LibraryManga) -> Unit,
    onClickContinueReading: ((LibraryManga) -> Unit)?,
    onClearSelection: () -> Unit,
    onSelectAll: () -> Unit,
    onInvertSelection: () -> Unit,
    selectionActions: LibrarySelectionActions,
    modifier: Modifier = Modifier,
) {
    val selecting = selection.isNotEmpty()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(start = 32.dp, end = 32.dp, top = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (selecting) {
                SelectionHeader(
                    count = selection.size,
                    onClearSelection = onClearSelection,
                    onSelectAll = onSelectAll,
                    onInvertSelection = onInvertSelection,
                )
            } else {
                LibraryHeader(
                    onClickFilter = onClickFilter,
                    onClickRefresh = onClickRefresh,
                    onClickGlobalUpdate = onClickGlobalUpdate,
                    onClickOpenRandomManga = onClickOpenRandomManga,
                )
                SearchField(query = searchQuery.orEmpty(), onQueryChange = onSearchQueryChange)
                if (!searchQuery.isNullOrEmpty()) {
                    EinkNavRow(
                        title = stringResource(MR.strings.action_global_search_query, searchQuery),
                        onClick = onGlobalSearchClicked,
                        minHeight = 44.dp,
                    )
                }
            }
            if (categories.size > 1 || categories.firstOrNull()?.isSystemCategory == false) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    categories.forEachIndexed { index, category ->
                        val count = getItemCount(category)
                        EinkChip(
                            text = if (count != null) "${category.visualName} $count" else category.visualName,
                            selected = index == currentCategoryIndex,
                            onClick = { onSelectCategory(index) },
                        )
                    }
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(start = 32.dp, end = 32.dp, top = 18.dp),
        ) {
            val gridHeight = maxHeight - PagerBarSpace + RowGap
            // At least two rows, shrinking covers from the design's 172dp when the screen is short
            val coverHeight = if (showCovers) {
                (gridHeight / 2 - CardTextHeight - RowGap).coerceIn(MinCoverHeight, MaxCoverHeight)
            } else {
                0.dp
            }
            val columns = when {
                !showCovers -> 1
                columnsOverride > 0 -> columnsOverride
                else -> ((maxWidth + ColumnGap) / (coverHeight / COVER_ASPECT + ColumnGap)).toInt().coerceIn(2, 6)
            }
            val rowHeight = if (showCovers) coverHeight + CardTextHeight + RowGap else ListRowHeight
            val rows = (gridHeight / rowHeight).toInt().coerceAtLeast(1)
            val pageSize = if (paged) columns * rows else items.size.coerceAtLeast(1)
            val pagination = rememberPagination(items.size, pageSize, key = currentCategoryIndex)
            val rowsOfItems = pagination.pageOf(items).chunked(columns)

            @Composable
            fun ItemRow(rowItems: List<LibraryItem>) {
                if (showCovers) {
                    Row(
                        modifier = Modifier.padding(bottom = RowGap),
                        horizontalArrangement = Arrangement.spacedBy(ColumnGap),
                    ) {
                        rowItems.forEach { item ->
                            CoverCard(
                                item = item,
                                coverHeight = coverHeight,
                                selected = item.id in selection,
                                selecting = selecting,
                                onClick = { onClickManga(item.libraryManga) },
                                onLongClick = { onLongClickManga(item.libraryManga) },
                                onClickContinueReading = onClickContinueReading
                                    ?.takeIf { item.unreadCount > 0 && !selecting }
                                    ?.let { { it(item.libraryManga) } },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                } else {
                    rowItems.forEach { item ->
                        TextRow(
                            item = item,
                            selected = item.id in selection,
                            onClick = { onClickManga(item.libraryManga) },
                            onLongClick = { onLongClickManga(item.libraryManga) },
                        )
                    }
                }
            }

            if (paged) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .pageSwipe { forward -> if (forward) pagination.next() else pagination.previous() },
                ) {
                    rowsOfItems.forEach { ItemRow(it) }
                    Spacer(Modifier.weight(1f))
                    if (!selecting) {
                        EinkPagerBar(pagination = pagination, modifier = Modifier.padding(bottom = 8.dp))
                    }
                }
            } else {
                ScrollbarLazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(rowsOfItems) { ItemRow(it) }
                }
            }
        }

        if (selecting) {
            SelectionActionBar(selectionActions)
        }
    }
}

@Composable
private fun LibraryHeader(
    onClickFilter: () -> Unit,
    onClickRefresh: () -> Unit,
    onClickGlobalUpdate: () -> Unit,
    onClickOpenRandomManga: () -> Unit,
) {
    EinkTitleRow(title = stringResource(MR.strings.label_library)) {
        EinkIconButton(
            icon = MaterialSymbols.Rounded.FilterList,
            contentDescription = stringResource(MR.strings.action_filter),
            onClick = onClickFilter,
        )
        EinkIconButton(
            icon = MaterialSymbols.Rounded.Refresh,
            contentDescription = stringResource(MR.strings.action_update_library),
            onClick = onClickGlobalUpdate,
        )
        Box {
            var expanded by remember { mutableStateOf(false) }
            EinkIconButton(
                icon = MaterialSymbols.Rounded.MoreVert,
                contentDescription = stringResource(MR.strings.action_menu_overflow_description),
                onClick = { expanded = true },
            )
            EinkDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                EinkMenuItem(
                    text = stringResource(MR.strings.action_update_category),
                    onClick = {
                        expanded = false
                        onClickRefresh()
                    },
                )
                EinkMenuItem(
                    text = stringResource(MR.strings.action_open_random_manga),
                    onClick = {
                        expanded = false
                        onClickOpenRandomManga()
                    },
                )
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String?) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val hint = stringResource(MR.strings.action_search_library)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(CircleShape)
            .border(EinkStrokeWidth, colors.onSurface, CircleShape)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(MaterialSymbols.Rounded.Search, contentDescription = null, modifier = Modifier.size(20.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(text = hint, fontSize = 15.sp, color = colors.onSurfaceVariant)
            }
            BasicTextField(
                value = query,
                onValueChange = { onQueryChange(it.ifEmpty { null }) },
                singleLine = true,
                textStyle = TextStyle(fontSize = 15.sp, color = colors.onSurface),
                cursorBrush = SolidColor(colors.onSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = hint },
            )
        }
        if (query.isNotEmpty()) {
            EinkIconButton(
                icon = MaterialSymbols.Rounded.Close,
                contentDescription = stringResource(MR.strings.action_reset),
                onClick = { onQueryChange(null) },
                small = true,
            )
        }
    }
}

@Composable
private fun SelectionHeader(
    count: Int,
    onClearSelection: () -> Unit,
    onSelectAll: () -> Unit,
    onInvertSelection: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EinkIconButton(
            icon = MaterialSymbols.Rounded.Close,
            contentDescription = stringResource(MR.strings.action_cancel),
            onClick = onClearSelection,
        )
        Text(
            text = stringResource(MR.strings.selection_count, count),
            style = MaterialTheme.typography.headlineMedium,
            fontSize = 30.sp,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        EinkPillButton(text = stringResource(MR.strings.action_select_all), onClick = onSelectAll, height = 44.dp)
        EinkPillButton(
            text = stringResource(MR.strings.action_select_inverse),
            onClick = onInvertSelection,
            height = 44.dp,
        )
    }
}

@Composable
private fun SelectionActionBar(actions: LibrarySelectionActions) {
    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
        HorizontalDivider(thickness = EinkStrokeWidth, color = MaterialTheme.colorScheme.onSurface)
        Row(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 10.dp)) {
            val item = Modifier.weight(1f)
            SelectionAction(
                MaterialSymbols.AutoMirroredRounded.Label,
                stringResource(MR.strings.action_move_category),
                item,
                actions.onChangeCategory,
            )
            SelectionAction(
                MaterialSymbols.Rounded.DoneAll,
                stringResource(MR.strings.action_mark_as_read),
                item,
                actions.onMarkRead,
            )
            SelectionAction(
                MaterialSymbols.Rounded.RemoveDone,
                stringResource(MR.strings.action_mark_as_unread),
                item,
                actions.onMarkUnread,
            )
            actions.onDownload?.let { onDownload ->
                Box(modifier = item) {
                    var expanded by remember { mutableStateOf(false) }
                    SelectionAction(
                        MaterialSymbols.Rounded.Download,
                        stringResource(MR.strings.action_download),
                        Modifier.fillMaxWidth(),
                    ) {
                        expanded = true
                    }
                    DownloadDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        onDownloadClicked = onDownload,
                    )
                }
            }
            SelectionAction(
                MaterialSymbols.Rounded.SwapCalls,
                stringResource(MR.strings.migrate),
                item,
                actions.onMigrate,
            )
            SelectionAction(
                MaterialSymbols.Rounded.Delete,
                stringResource(MR.strings.action_remove_from_library),
                item,
                actions.onDelete,
            )
        }
    }
}

@Composable
private fun SelectionAction(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .height(64.dp)
            .combinedClickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun CoverCard(
    item: LibraryItem,
    coverHeight: Dp,
    selected: Boolean,
    selecting: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onClickContinueReading: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val manga = item.libraryManga.manga
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .semantics { this.selected = selected }
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(coverHeight)
                .then(
                    if (selected) {
                        Modifier.border(3.dp, colors.onSurface, RectangleShape).padding(5.dp)
                    } else {
                        Modifier
                    },
                ),
        ) {
            AsyncImage(
                model = MangaCover(
                    mangaId = manga.id,
                    sourceId = manga.source,
                    isMangaFavorite = manga.favorite,
                    url = manga.thumbnailUrl,
                    lastModified = manga.coverLastModified,
                ),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = coverColorFilter(),
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.secondaryContainer)
                    .border(EinkStrokeWidth, colors.onSurface, RectangleShape),
            )
            // Badges hold zero for the counts the display settings turn off
            if (item.badges.downloadCount > 0 && !selecting) {
                Row(
                    modifier = Modifier
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(EinkStrokeWidth, colors.onSurface, CircleShape)
                        .padding(start = 4.dp, end = 6.dp)
                        .semantics(mergeDescendants = true) {},
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(MaterialSymbols.Rounded.Download, contentDescription = null, modifier = Modifier.size(12.dp))
                    Text(text = item.badges.downloadCount.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (selecting) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (selected) colors.onSurface else colors.surface)
                        .border(2.dp, colors.onSurface, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(
                            MaterialSymbols.Rounded.Check,
                            null,
                            tint = colors.surface,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            onClickContinueReading?.let {
                val label = stringResource(MR.strings.action_resume)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .height(26.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(EinkStrokeWidth, colors.onSurface, CircleShape)
                        .combinedClickable(role = Role.Button, onClick = it)
                        .padding(start = 10.dp, end = 7.dp)
                        .semantics(mergeDescendants = true) { contentDescription = label },
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (item.badges.unreadCount > 0) {
                        Text(text = item.badges.unreadCount.toString(), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Icon(
                        MaterialSymbols.RoundedFilled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
        Text(
            text = manga.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            text = progressText(item.libraryManga),
            fontSize = 12.sp,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Composable
private fun TextRow(
    item: LibraryItem,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (selected) colors.secondaryContainer else colors.surface)
            .semantics { this.selected = selected }
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(ListRowHeight - 1.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = item.libraryManga.manga.title,
                fontSize = 15.sp,
                fontWeight = if (item.unreadCount > 0) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(text = progressText(item.libraryManga), fontSize = 13.sp, color = colors.onSurfaceVariant)
        }
        HorizontalDivider(thickness = 1.dp, color = colors.onSurface)
    }
}

/**
 * Reading progress from the counts the library already loads; the last read chapter's number isn't among them.
 */
@Composable
private fun progressText(manga: LibraryManga): String = when {
    manga.totalChapters == 0L -> stringResource(MR.strings.library_no_chapters)
    manga.unreadCount == 0L -> stringResource(MR.strings.library_all_read)
    manga.readCount == 0L -> pluralStringResource(
        MR.plurals.manga_num_chapters,
        manga.totalChapters.toInt(),
        manga.totalChapters.toString(),
    )
    else -> stringResource(MR.strings.library_read_progress, manga.readCount, manga.totalChapters)
}

private val MaxCoverHeight = 172.dp
private val MinCoverHeight = 110.dp
private val CardTextHeight = 46.dp

// Height over width of the design's cards
private const val COVER_ASPECT = 1.41f
private val ColumnGap = 16.dp
private val RowGap = 18.dp
private val ListRowHeight = 54.dp
private val PagerBarSpace = 60.dp
