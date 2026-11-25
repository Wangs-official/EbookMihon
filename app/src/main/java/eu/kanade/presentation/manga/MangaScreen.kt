package eu.kanade.presentation.manga

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastAll
import androidx.compose.ui.util.fastAny
import androidx.compose.ui.util.fastMap
import coil3.request.ImageRequest
import eu.kanade.presentation.components.DownloadDropdownMenu
import eu.kanade.presentation.components.EinkTitleRow
import eu.kanade.presentation.components.relativeDateText
import eu.kanade.presentation.manga.components.ChapterDownloadAction
import eu.kanade.presentation.manga.components.ChapterHeader
import eu.kanade.presentation.manga.components.MangaBottomActionMenu
import eu.kanade.presentation.manga.components.MangaChapterListItem
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.presentation.util.formatChapterNumber
import eu.kanade.tachiyomi.data.download.model.Download
import eu.kanade.tachiyomi.source.model.SManga
import eu.kanade.tachiyomi.ui.manga.ChapterList
import eu.kanade.tachiyomi.ui.manga.MangaViewModel
import eu.kanade.tachiyomi.util.system.copyToClipboard
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import mihon.app.di.appGraph
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredroundedfilled.ViewList
import mihon.icons.materialsymbols.rounded.Check
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.Favorite
import mihon.icons.materialsymbols.rounded.FilterList
import mihon.icons.materialsymbols.rounded.FormatListNumbered
import mihon.icons.materialsymbols.rounded.HourglassEmpty
import mihon.icons.materialsymbols.rounded.MoreVert
import mihon.icons.materialsymbols.rounded.Public
import mihon.icons.materialsymbols.rounded.Sync
import mihon.icons.materialsymbols.roundedfilled.Favorite
import mihon.icons.materialsymbols.roundedfilled.PlayArrow
import tachiyomi.domain.chapter.model.Chapter
import tachiyomi.domain.library.service.LibraryPreferences
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.source.model.StubSource
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.eink.EinkDropdownMenu
import tachiyomi.presentation.core.components.eink.EinkHeaderPager
import tachiyomi.presentation.core.components.eink.EinkIconButton
import tachiyomi.presentation.core.components.eink.EinkMenuDivider
import tachiyomi.presentation.core.components.eink.EinkMenuItem
import tachiyomi.presentation.core.components.eink.EinkPillButton
import tachiyomi.presentation.core.components.eink.EinkStrokeWidth
import tachiyomi.presentation.core.components.eink.Pagination
import tachiyomi.presentation.core.components.eink.pageSwipe
import tachiyomi.presentation.core.components.eink.rememberPagination
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.TitleFontFamily
import tachiyomi.presentation.core.theme.disabledContent
import tachiyomi.presentation.core.util.collectAsState
import tachiyomi.source.local.isLocal
import kotlin.time.Clock
import kotlin.time.Instant

@Composable
fun MangaScreen(
    state: MangaViewModel.State.Success,
    snackbarHostState: SnackbarHostState,
    nextUpdate: Instant?,
    navigateUp: () -> Unit,
    onChapterClicked: (Chapter) -> Unit,
    onDownloadChapter: ((List<ChapterList.Item>, ChapterDownloadAction) -> Unit)?,
    downloadProgressProvider: (chapterId: Long) -> Int,
    onAddToLibraryClicked: () -> Unit,
    onWebViewClicked: (() -> Unit)?,
    onWebViewLongClicked: (() -> Unit)?,
    onTrackingClicked: () -> Unit,

    // For tags menu
    onTagSearch: (String) -> Unit,

    onFilterButtonClicked: () -> Unit,
    onRefresh: () -> Unit,
    onContinueReading: () -> Unit,
    onSearch: (query: String, global: Boolean) -> Unit,

    // For cover dialog
    onCoverClicked: () -> Unit,

    // For top action menu
    onShareClicked: (() -> Unit)?,
    onDownloadActionClicked: ((DownloadAction) -> Unit)?,
    onEditCategoryClicked: (() -> Unit)?,
    onEditFetchIntervalClicked: (() -> Unit)?,
    onMigrateClicked: (() -> Unit)?,
    onEditNotesClicked: () -> Unit,

    // For bottom action menu
    onMultiBookmarkClicked: (List<Chapter>, bookmarked: Boolean) -> Unit,
    onMultiMarkAsReadClicked: (List<Chapter>, markAsRead: Boolean) -> Unit,
    onMarkPreviousAsReadClicked: (Chapter) -> Unit,
    onMultiDeleteClicked: (List<Chapter>) -> Unit,

    // Chapter selection
    onChapterSelected: (ChapterList.Item, Boolean, Boolean) -> Unit,
    onAllChapterSelected: (Boolean) -> Unit,
    onInvertSelection: () -> Unit,
) {
    val context = LocalContext.current
    val manga = state.manga
    val selecting = state.isAnySelected
    val chapters = remember(state.chapterListItems) { state.chapterListItems.filterIsInstance<ChapterList.Item>() }
    val gridPreference = remember { context.appGraph.uiPreferences.mangaChapterGrid }
    val grid by gridPreference.collectAsState()

    BackHandler(enabled = selecting) {
        onAllChapterSelected(false)
    }

    Scaffold(
        bottomBar = {
            SharedMangaBottomActionMenu(
                selected = state.selectedChapters,
                onMultiBookmarkClicked = onMultiBookmarkClicked,
                onMultiMarkAsReadClicked = onMultiMarkAsReadClicked,
                onMarkPreviousAsReadClicked = onMarkPreviousAsReadClicked,
                onDownloadChapter = onDownloadChapter,
                onMultiDeleteClicked = onMultiDeleteClicked,
                fillFraction = 1f,
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(contentPadding)
                .padding(top = 20.dp),
        ) {
            val sidePadding = Modifier.padding(horizontal = 32.dp)
            if (selecting) {
                SelectionHeader(
                    count = state.selectedChapters.size,
                    onClearSelection = { onAllChapterSelected(false) },
                    onSelectAll = { onAllChapterSelected(true) },
                    onInvertSelection = onInvertSelection,
                    modifier = sidePadding,
                )
            } else {
                MangaHeader(
                    hasFilters = state.filterActive,
                    grid = grid,
                    onGridChange = gridPreference::set,
                    navigateUp = navigateUp,
                    onClickFilter = onFilterButtonClicked,
                    onClickShare = onShareClicked,
                    onClickDownload = onDownloadActionClicked,
                    onClickEditCategory = onEditCategoryClicked,
                    onClickRefresh = onRefresh,
                    onClickMigrate = onMigrateClicked,
                    onClickEditNotes = onEditNotesClicked,
                    modifier = sidePadding,
                )
            }
            MangaInfo(
                manga = manga,
                sourceName = state.sourceName,
                isStubSource = state.source is StubSource,
                nextUpdate = nextUpdate,
                expandByDefault = state.isFromSource,
                onCoverClick = onCoverClicked,
                onTagSearch = onTagSearch,
                onSearch = onSearch,
                onEditNotes = onEditNotesClicked,
                modifier = sidePadding,
            )
            if (!selecting) {
                QuickActions(
                    hasUnread = state.hasUnreadChapters,
                    hasRead = state.hasReadChapters,
                    favorite = manga.favorite,
                    trackingCount = state.trackingCount,
                    onContinueReading = onContinueReading,
                    onAddToLibraryClicked = onAddToLibraryClicked,
                    onEditCategory = onEditCategoryClicked,
                    onEditIntervalClicked = onEditFetchIntervalClicked,
                    onTrackingClicked = onTrackingClicked,
                    onWebViewClicked = onWebViewClicked,
                    onWebViewLongClicked = onWebViewLongClicked,
                    modifier = sidePadding.padding(top = 12.dp),
                )
            }
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = 14.dp),
            ) {
                val listHeight = maxHeight - ChapterHeaderHeight
                val pageSize = if (grid) {
                    val rows = ((listHeight - TileGap) / (TileHeight + TileGap)).toInt().coerceAtLeast(1)
                    rows * GRID_COLUMNS
                } else {
                    (listHeight / ChapterRowHeight).toInt().coerceAtLeast(1)
                }
                val pagination = rememberPagination(chapters.size, pageSize, key = grid)
                Column(modifier = Modifier.fillMaxSize()) {
                    ChapterHeader(
                        chapters = chapters,
                        missingCount = state.missingChapterCount,
                        pagination = pagination,
                        modifier = sidePadding,
                    )
                    val onClickItem: (ChapterList.Item) -> Unit = { item ->
                        onChapterItemClick(
                            chapterItem = item,
                            isAnyChapterSelected = selecting,
                            onToggleSelection = { onChapterSelected(item, !item.selected, false) },
                            onChapterClicked = onChapterClicked,
                        )
                    }
                    val onLongClickItem: (ChapterList.Item) -> Unit = { item ->
                        onChapterSelected(item, !item.selected, true)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clipToBounds()
                            .pageSwipe { forward -> if (forward) pagination.next() else pagination.previous() },
                    ) {
                        val page = pagination.pageOf(chapters)
                        if (grid) {
                            ChapterGrid(
                                manga = manga,
                                chapters = page,
                                onClick = onClickItem,
                                onLongClick = onLongClickItem,
                                modifier = sidePadding.padding(top = TileGap),
                            )
                        } else {
                            Column {
                                page.forEach { item ->
                                    ChapterRow(
                                        manga = manga,
                                        item = item,
                                        selecting = selecting,
                                        downloadProgressProvider = downloadProgressProvider,
                                        onClick = { onClickItem(item) },
                                        onLongClick = { onLongClickItem(item) },
                                        onDownloadChapter = onDownloadChapter,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MangaHeader(
    hasFilters: Boolean,
    grid: Boolean,
    onGridChange: (Boolean) -> Unit,
    navigateUp: () -> Unit,
    onClickFilter: () -> Unit,
    onClickShare: (() -> Unit)?,
    onClickDownload: ((DownloadAction) -> Unit)?,
    onClickEditCategory: (() -> Unit)?,
    onClickRefresh: () -> Unit,
    onClickMigrate: (() -> Unit)?,
    onClickEditNotes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EinkTitleRow(title = {}, navigateUp = navigateUp, modifier = modifier) {
        if (onClickDownload != null) {
            Box {
                var expanded by remember { mutableStateOf(false) }
                EinkIconButton(
                    icon = MaterialSymbols.Rounded.Download,
                    contentDescription = stringResource(MR.strings.manga_download),
                    onClick = { expanded = true },
                )
                DownloadDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    onDownloadClicked = onClickDownload,
                )
            }
        }
        EinkIconButton(
            icon = MaterialSymbols.Rounded.FilterList,
            contentDescription = stringResource(MR.strings.action_filter),
            onClick = onClickFilter,
            selected = hasFilters,
        )
        Box {
            var expanded by remember { mutableStateOf(false) }
            val close = { expanded = false }
            EinkIconButton(
                icon = MaterialSymbols.Rounded.MoreVert,
                contentDescription = stringResource(MR.strings.action_menu_overflow_description),
                onClick = { expanded = true },
                selected = expanded,
            )
            EinkDropdownMenu(expanded = expanded, onDismissRequest = close) {
                Text(
                    text = stringResource(MR.strings.manga_chapter_display),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 4.dp),
                )
                EinkMenuItem(
                    text = stringResource(MR.strings.manga_chapter_display_list),
                    icon = MaterialSymbols.AutoMirroredRoundedFilled.ViewList,
                    checked = !grid,
                    onClick = {
                        close()
                        onGridChange(false)
                    },
                )
                EinkMenuItem(
                    text = stringResource(MR.strings.manga_chapter_display_grid),
                    icon = MaterialSymbols.Rounded.FormatListNumbered,
                    checked = grid,
                    onClick = {
                        close()
                        onGridChange(true)
                    },
                )
                EinkMenuDivider()
                EinkMenuItem(
                    text = stringResource(MR.strings.action_webview_refresh),
                    onClick = {
                        close()
                        onClickRefresh()
                    },
                )
                onClickEditCategory?.let {
                    EinkMenuItem(
                        text = stringResource(MR.strings.action_edit_categories),
                        onClick = {
                            close()
                            it()
                        },
                    )
                }
                onClickMigrate?.let {
                    EinkMenuItem(
                        text = stringResource(MR.strings.action_migrate),
                        onClick = {
                            close()
                            it()
                        },
                    )
                }
                onClickShare?.let {
                    EinkMenuItem(
                        text = stringResource(MR.strings.action_share),
                        onClick = {
                            close()
                            it()
                        },
                    )
                }
                EinkMenuItem(
                    text = stringResource(MR.strings.action_notes),
                    onClick = {
                        close()
                        onClickEditNotes()
                    },
                )
            }
        }
    }
}

@Composable
private fun SelectionHeader(
    count: Int,
    onClearSelection: () -> Unit,
    onSelectAll: () -> Unit,
    onInvertSelection: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EinkTitleRow(
        title = {
            Text(
                text = stringResource(MR.strings.manga_selected_count, count),
                fontSize = 26.sp,
                maxLines = 1,
            )
        },
        navigateUp = onClearSelection,
        navigationIcon = MaterialSymbols.Rounded.Close,
        navigationDescription = stringResource(MR.strings.action_cancel),
        modifier = modifier,
    ) {
        EinkPillButton(text = stringResource(MR.strings.action_select_all), onClick = onSelectAll, height = 44.dp)
        EinkPillButton(
            text = stringResource(MR.strings.action_select_inverse),
            onClick = onInvertSelection,
            height = 44.dp,
        )
    }
}

@Composable
private fun MangaInfo(
    manga: Manga,
    sourceName: String,
    isStubSource: Boolean,
    nextUpdate: Instant?,
    expandByDefault: Boolean,
    onCoverClick: () -> Unit,
    onTagSearch: (String) -> Unit,
    onSearch: (query: String, global: Boolean) -> Unit,
    onEditNotes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    var expanded by rememberSaveable(manga.id) { mutableStateOf(expandByDefault) }
    val description = manga.description?.trim().orEmpty()
    val tags = manga.genre.orEmpty().filter { it.isNotBlank() }
    Column(modifier = modifier.padding(top = 16.dp)) {
        // The details sit beside the cover and end with it, so the chapters below get most of the page
        Row(
            modifier = Modifier.height(CoverHeight),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            MangaCover.Book(
                modifier = Modifier
                    .width(CoverWidth)
                    .fillMaxHeight()
                    .border(EinkStrokeWidth, colors.onSurface),
                data = ImageRequest.Builder(context).data(manga).build(),
                contentDescription = stringResource(MR.strings.manga_cover),
                shape = RectangleShape,
                onClick = onCoverClick,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = manga.title.ifBlank { stringResource(MR.strings.unknown_title) },
                    fontFamily = TitleFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.combinedClickable(
                        onClick = { if (manga.title.isNotBlank()) onSearch(manga.title, true) },
                        onLongClick = { context.copyToClipboard(manga.title, manga.title) },
                    ),
                )
                val people = listOfNotNull(manga.author, manga.artist)
                    .filter { it.isNotBlank() }
                    .distinct()
                    .joinToString(" / ")
                Text(
                    text = listOfNotNull(
                        people.ifEmpty { null },
                        listOfNotNull(
                            statusText(manga.status),
                            sourceName + if (isStubSource) {
                                " (" + stringResource(
                                    MR.strings.not_installed,
                                ) + ")"
                            } else {
                                ""
                            },
                            nextUpdateText(nextUpdate).takeIf { manga.favorite },
                        ).joinToString(" · "),
                    ).joinToString(" | "),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = description,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = colors.onSurfaceVariant,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clickable { expanded = !expanded },
                )
                if (tags.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        maxLines = 1,
                    ) {
                        tags.forEach { tag -> Tag(text = tag, onClick = { onTagSearch(tag) }) }
                    }
                }
            }
        }
        if (expanded && (description.isNotEmpty() || manga.notes.isNotBlank() || tags.isNotEmpty())) {
            Column(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .clickable { expanded = false },
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (description.isNotEmpty()) {
                    Text(text = description, fontSize = 13.sp, lineHeight = 21.sp, color = colors.onSurfaceVariant)
                }
                if (manga.notes.isNotBlank()) {
                    Text(
                        text = manga.notes,
                        fontSize = 13.sp,
                        lineHeight = 21.sp,
                        modifier = Modifier.clickable(onClick = onEditNotes),
                    )
                }
                if (tags.size > 1) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        tags.forEach { tag -> Tag(text = tag, onClick = { onTagSearch(tag) }) }
                    }
                }
                Text(
                    text = stringResource(MR.strings.manga_info_collapse),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun Tag(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(26.dp)
            .clip(CircleShape)
            .border(EinkStrokeWidth, MaterialTheme.colorScheme.onSurface, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, fontSize = 12.sp, maxLines = 1)
    }
}

@Composable
private fun QuickActions(
    hasUnread: Boolean,
    hasRead: Boolean,
    favorite: Boolean,
    trackingCount: Int,
    onContinueReading: () -> Unit,
    onAddToLibraryClicked: () -> Unit,
    onEditCategory: (() -> Unit)?,
    onEditIntervalClicked: (() -> Unit)?,
    onTrackingClicked: () -> Unit,
    onWebViewClicked: (() -> Unit)?,
    onWebViewLongClicked: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        EinkPillButton(
            text = stringResource(
                when {
                    !hasUnread -> MR.strings.library_all_read
                    hasRead -> MR.strings.manga_continue_reading
                    else -> MR.strings.manga_start_reading
                },
            ),
            onClick = onContinueReading,
            primary = true,
            enabled = hasUnread,
            leadingIcon = MaterialSymbols.RoundedFilled.PlayArrow,
            modifier = Modifier.weight(1f),
        )
        QuickAction(
            icon = if (favorite) MaterialSymbols.RoundedFilled.Favorite else MaterialSymbols.Rounded.Favorite,
            description = stringResource(if (favorite) MR.strings.in_library else MR.strings.add_to_library),
            filled = favorite,
            onClick = onAddToLibraryClicked,
            onLongClick = onEditCategory,
        )
        if (favorite && onEditIntervalClicked != null) {
            QuickAction(
                icon = MaterialSymbols.Rounded.HourglassEmpty,
                description = stringResource(MR.strings.manga_update_interval),
                onClick = onEditIntervalClicked,
            )
        }
        QuickAction(
            icon = if (trackingCount == 0) MaterialSymbols.Rounded.Sync else MaterialSymbols.Rounded.Check,
            description = if (trackingCount == 0) {
                stringResource(MR.strings.manga_tracking_tab)
            } else {
                pluralStringResource(MR.plurals.num_trackers, count = trackingCount, trackingCount)
            },
            filled = trackingCount > 0,
            onClick = onTrackingClicked,
        )
        if (onWebViewClicked != null) {
            QuickAction(
                icon = MaterialSymbols.Rounded.Public,
                description = stringResource(MR.strings.action_web_view),
                onClick = onWebViewClicked,
                onLongClick = onWebViewLongClicked,
            )
        }
    }
}

@Composable
private fun QuickAction(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    filled: Boolean = false,
    onLongClick: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(width = 56.dp, height = 48.dp)
            .clip(CircleShape)
            .background(if (filled) colors.onSurface else colors.surface)
            .border(EinkStrokeWidth, colors.onSurface, CircleShape)
            .combinedClickable(role = Role.Button, onClick = onClick, onLongClick = onLongClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (filled) colors.surface else colors.onSurface,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun ChapterHeader(
    chapters: List<ChapterList.Item>,
    missingCount: Int,
    pagination: Pagination,
    modifier: Modifier = Modifier,
) {
    val summary = buildList {
        add(stringResource(MR.strings.manga_chapters_read, chapters.count { it.chapter.read }))
        add(stringResource(MR.strings.manga_chapters_downloaded, chapters.count { it.isDownloaded }))
        if (missingCount > 0) add(pluralStringResource(MR.plurals.missing_chapters, missingCount, missingCount))
    }.joinToString(" · ")
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(ChapterHeaderHeight - EinkStrokeWidth),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(MR.strings.manga_chapter_count, chapters.size),
                fontFamily = TitleFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                maxLines = 1,
            )
            Text(
                text = summary,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            EinkHeaderPager(pagination = pagination)
        }
        HorizontalDivider(thickness = EinkStrokeWidth, color = MaterialTheme.colorScheme.onSurface)
    }
}

/**
 * Chapters fetched since the title was added to the library and not read yet, as the Updates tab counts them.
 */
private fun ChapterList.Item.isNew(manga: Manga): Boolean {
    val addedAt = manga.favoriteAt ?: return false
    return !chapter.read && chapter.dateFetch > addedAt
}

@Composable
private fun ChapterRow(
    manga: Manga,
    item: ChapterList.Item,
    selecting: Boolean,
    downloadProgressProvider: (chapterId: Long) -> Int,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDownloadChapter: ((List<ChapterList.Item>, ChapterDownloadAction) -> Unit)?,
) {
    val haptic = LocalHapticFeedback.current
    MangaChapterListItem(
        title = if (manga.displayMode == Manga.CHAPTER_DISPLAY_NUMBER) {
            stringResource(MR.strings.display_mode_chapter, formatChapterNumber(item.chapter.chapterNumber))
        } else {
            item.chapter.name
        },
        date = relativeDateText(item.chapter.dateUpload),
        readProgress = item.chapter.lastPageRead
            .takeIf { !item.chapter.read && it > 0L }
            ?.let { stringResource(MR.strings.chapter_progress, it + 1) },
        scanlator = item.chapter.scanlator.takeIf { !it.isNullOrBlank() },
        read = item.chapter.read,
        bookmark = item.chapter.bookmark,
        new = item.isNew(manga),
        selecting = selecting,
        selected = item.selected,
        downloadIndicatorEnabled = !selecting && !manga.isLocal(),
        downloadStateProvider = { item.downloadState },
        downloadProgressProvider = { downloadProgressProvider(item.id) },
        chapterSwipeStartAction = LibraryPreferences.ChapterSwipeAction.Disabled,
        chapterSwipeEndAction = LibraryPreferences.ChapterSwipeAction.Disabled,
        onLongClick = {
            onLongClick()
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        },
        onClick = onClick,
        onDownloadClick = onDownloadChapter?.let { download -> { download(listOf(item), it) } },
        onChapterSwipe = {},
        modifier = Modifier.height(ChapterRowHeight),
    )
}

@Composable
private fun ChapterGrid(
    manga: Manga,
    chapters: List<ChapterList.Item>,
    onClick: (ChapterList.Item) -> Unit,
    onLongClick: (ChapterList.Item) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(TileGap)) {
        chapters.chunked(GRID_COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(TileGap)) {
                row.forEach { item ->
                    ChapterTile(
                        item = item,
                        new = item.isNew(manga),
                        onClick = { onClick(item) },
                        onLongClick = { onLongClick(item) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(GRID_COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/**
 * A chapter as its number: filled when new, grey when read, with corner marks for downloads and bookmarks.
 */
@Composable
private fun ChapterTile(
    item: ChapterList.Item,
    new: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val read = item.chapter.read
    val shape = RoundedCornerShape(10.dp)
    val content = when {
        new -> colors.surface
        read -> colors.disabledContent
        else -> colors.onSurface
    }
    val number = formatChapterNumber(item.chapter.chapterNumber)
    val label = stringResource(MR.strings.display_mode_chapter, number)
    Box(
        modifier = modifier
            .height(TileHeight)
            .clip(shape)
            .background(if (new) colors.onSurface else colors.surface)
            .border(
                width = if (item.selected) 3.dp else EinkStrokeWidth,
                color = if (read && !item.selected) colors.disabledContent else colors.onSurface,
                shape = shape,
            )
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = number,
            fontSize = 16.sp,
            fontWeight = if (read) FontWeight.Medium else FontWeight.Bold,
            color = content,
            maxLines = 1,
        )
        if (item.selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(16.dp)
                    .background(colors.onSurface, CircleShape)
                    .border(EinkStrokeWidth, colors.surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = MaterialSymbols.Rounded.Check,
                    contentDescription = null,
                    tint = colors.surface,
                    modifier = Modifier.size(12.dp),
                )
            }
        } else if (item.isDownloaded) {
            Icon(
                imageVector = MaterialSymbols.Rounded.Download,
                contentDescription = null,
                tint = content,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(11.dp),
            )
        }
        if (item.chapter.bookmark) {
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(13.dp),
            ) {
                drawPath(
                    Path().apply {
                        moveTo(0f, 0f)
                        lineTo(size.width, 0f)
                        lineTo(0f, size.height)
                        close()
                    },
                    color = content,
                )
            }
        }
        if (!read && item.chapter.lastPageRead > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(content),
            )
        }
    }
}

@Composable
private fun statusText(status: Long): String = stringResource(
    when (status) {
        SManga.ONGOING.toLong() -> MR.strings.ongoing
        SManga.COMPLETED.toLong() -> MR.strings.completed
        SManga.LICENSED.toLong() -> MR.strings.licensed
        SManga.PUBLISHING_FINISHED.toLong() -> MR.strings.publishing_finished
        SManga.CANCELLED.toLong() -> MR.strings.cancelled
        SManga.ON_HIATUS.toLong() -> MR.strings.on_hiatus
        else -> MR.strings.unknown
    },
)

@Composable
private fun nextUpdateText(nextUpdate: Instant?): String? {
    nextUpdate ?: return null
    val days = remember(nextUpdate) {
        Clock.System.now().daysUntil(nextUpdate, TimeZone.currentSystemDefault()).coerceAtLeast(0)
    }
    return if (days == 0) {
        stringResource(MR.strings.manga_interval_expected_update_soon)
    } else {
        stringResource(MR.strings.manga_next_update, pluralStringResource(MR.plurals.day, days, days))
    }
}

private val CoverWidth = 110.dp
private val CoverHeight = 156.dp
private val ChapterHeaderHeight = 46.dp
private val ChapterRowHeight = 48.dp
private val TileHeight = 44.dp
private val TileGap = 8.dp
private const val GRID_COLUMNS = 6

@Composable
private fun SharedMangaBottomActionMenu(
    selected: List<ChapterList.Item>,
    onMultiBookmarkClicked: (List<Chapter>, bookmarked: Boolean) -> Unit,
    onMultiMarkAsReadClicked: (List<Chapter>, markAsRead: Boolean) -> Unit,
    onMarkPreviousAsReadClicked: (Chapter) -> Unit,
    onDownloadChapter: ((List<ChapterList.Item>, ChapterDownloadAction) -> Unit)?,
    onMultiDeleteClicked: (List<Chapter>) -> Unit,
    fillFraction: Float,
    modifier: Modifier = Modifier,
) {
    MangaBottomActionMenu(
        visible = selected.isNotEmpty(),
        modifier = modifier.fillMaxWidth(fillFraction),
        onBookmarkClicked = {
            onMultiBookmarkClicked.invoke(selected.fastMap { it.chapter }, true)
        }.takeIf { selected.fastAny { !it.chapter.bookmark } },
        onRemoveBookmarkClicked = {
            onMultiBookmarkClicked.invoke(selected.fastMap { it.chapter }, false)
        }.takeIf { selected.fastAll { it.chapter.bookmark } },
        onMarkAsReadClicked = {
            onMultiMarkAsReadClicked(selected.fastMap { it.chapter }, true)
        }.takeIf { selected.fastAny { !it.chapter.read } },
        onMarkAsUnreadClicked = {
            onMultiMarkAsReadClicked(selected.fastMap { it.chapter }, false)
        }.takeIf { selected.fastAny { it.chapter.read || it.chapter.lastPageRead > 0 } },
        onMarkPreviousAsReadClicked = {
            onMarkPreviousAsReadClicked(selected[0].chapter)
        }.takeIf { selected.size == 1 },
        onDownloadClicked = {
            onDownloadChapter!!(selected.toList(), ChapterDownloadAction.START)
        }.takeIf {
            onDownloadChapter != null && selected.fastAny { it.downloadState != Download.State.DOWNLOADED }
        },
        onDeleteClicked = {
            onMultiDeleteClicked(selected.fastMap { it.chapter })
        }.takeIf {
            selected.fastAny { it.downloadState == Download.State.DOWNLOADED }
        },
    )
}

private fun onChapterItemClick(
    chapterItem: ChapterList.Item,
    isAnyChapterSelected: Boolean,
    onToggleSelection: (Boolean) -> Unit,
    onChapterClicked: (Chapter) -> Unit,
) {
    when {
        chapterItem.selected -> onToggleSelection(false)
        isAnyChapterSelected -> onToggleSelection(true)
        else -> onChapterClicked(chapterItem.chapter)
    }
}
