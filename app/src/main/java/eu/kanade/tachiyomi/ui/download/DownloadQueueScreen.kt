package eu.kanade.tachiyomi.ui.download

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.components.DropdownMenu
import eu.kanade.presentation.components.NestedMenuItem
import eu.kanade.presentation.download.DownloadQueueList
import mihon.core.navigation.LocalNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.Sort
import mihon.icons.materialsymbols.roundedfilled.Pause
import mihon.icons.materialsymbols.roundedfilled.PlayArrow
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.eink.EinkPillButton
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen

@Composable
fun DownloadQueueScreen() {
    val navigator = LocalNavigator.current
    val viewModel = metroViewModel<DownloadQueueViewModel>()
    val downloadList by viewModel.state.collectAsStateWithLifecycle()
    val downloadCount by remember {
        derivedStateOf { downloadList.sumOf { it.downloads.size } }
    }

    val isRunning by viewModel.isDownloaderRunning.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            AppBar(
                title = stringResource(MR.strings.label_download_queue),
                subtitle = if (downloadCount > 0) {
                    val summary = pluralStringResource(MR.plurals.download_queue_summary, downloadCount, downloadCount)
                    if (isRunning) summary else summary + " · " + stringResource(MR.strings.paused)
                } else {
                    null
                },
                navigateUp = navigator::pop,
                actions = {
                    if (downloadList.isNotEmpty()) {
                        var sortExpanded by remember { mutableStateOf(false) }
                        val onDismissRequest = { sortExpanded = false }
                        DropdownMenu(
                            expanded = sortExpanded,
                            onDismissRequest = onDismissRequest,
                        ) {
                            NestedMenuItem(
                                text = { Text(text = stringResource(MR.strings.action_order_by_upload_date)) },
                                children = { closeMenu ->
                                    DropdownMenuItem(
                                        text = { Text(text = stringResource(MR.strings.action_newest)) },
                                        onClick = {
                                            viewModel.reorderQueue(
                                                { it.chapter.dateUpload },
                                                true,
                                            )
                                            closeMenu()
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(text = stringResource(MR.strings.action_oldest)) },
                                        onClick = {
                                            viewModel.reorderQueue(
                                                { it.chapter.dateUpload },
                                                false,
                                            )
                                            closeMenu()
                                        },
                                    )
                                },
                            )
                            NestedMenuItem(
                                text = { Text(text = stringResource(MR.strings.action_order_by_chapter_number)) },
                                children = { closeMenu ->
                                    DropdownMenuItem(
                                        text = { Text(text = stringResource(MR.strings.action_asc)) },
                                        onClick = {
                                            viewModel.reorderQueue(
                                                { it.chapter.chapterNumber },
                                                false,
                                            )
                                            closeMenu()
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(text = stringResource(MR.strings.action_desc)) },
                                        onClick = {
                                            viewModel.reorderQueue(
                                                { it.chapter.chapterNumber },
                                                true,
                                            )
                                            closeMenu()
                                        },
                                    )
                                },
                            )
                        }

                        AppBarActions(
                            listOf(
                                AppBar.Action(
                                    title = stringResource(MR.strings.action_sort),
                                    icon = MaterialSymbols.AutoMirroredRounded.Sort,
                                    onClick = { sortExpanded = true },
                                ),
                                AppBar.OverflowAction(
                                    title = stringResource(MR.strings.action_cancel_all),
                                    onClick = { viewModel.clearQueue() },
                                ),
                            ),
                        )
                    }
                },
            )
        },
        bottomBar = {
            if (downloadList.isNotEmpty()) {
                EinkPillButton(
                    text = stringResource(if (isRunning) MR.strings.action_pause else MR.strings.action_resume),
                    onClick = {
                        if (isRunning) viewModel.pauseDownloads() else viewModel.startDownloads()
                    },
                    primary = true,
                    leadingIcon = if (isRunning) {
                        MaterialSymbols.RoundedFilled.Pause
                    } else {
                        MaterialSymbols.RoundedFilled.PlayArrow
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 12.dp),
                )
            }
        },
    ) { contentPadding ->
        if (downloadList.isEmpty()) {
            EmptyScreen(
                stringRes = MR.strings.information_no_downloads,
                modifier = Modifier.padding(contentPadding),
            )
            return@Scaffold
        }

        DownloadQueueList(
            sections = downloadList,
            lazyListState = rememberLazyListState(),
            contentPadding = contentPadding,
            onReorder = viewModel::reorder,
            onMove = viewModel::move,
            onMoveSeries = viewModel::moveSeries,
            onCancel = { viewModel.cancel(listOf(it)) },
            onCancelSeries = viewModel::cancelSeries,
        )
    }
}
