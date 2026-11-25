package eu.kanade.presentation.manga.components

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.updatePadding
import ca.mpreg.webgpuviewer.renderer.GainmapInput
import ca.mpreg.webgpuviewer.renderer.Image
import ca.mpreg.webgpuviewer.viewer.ImagePage
import ca.mpreg.webgpuviewer.viewer.ImageViewer
import ca.mpreg.webgpuviewer.viewer.ImageViewerState
import coil3.asDrawable
import coil3.imageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.size.Size
import eu.kanade.presentation.components.EinkTitleRow
import eu.kanade.presentation.manga.EditCoverAction
import eu.kanade.tachiyomi.data.coil.ImageDecoder
import eu.kanade.tachiyomi.data.coil.newDecoder
import eu.kanade.tachiyomi.ui.reader.viewer.ReaderPageImageView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mihon.app.di.appGraph
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Edit
import mihon.icons.materialsymbols.rounded.Save
import mihon.icons.materialsymbols.rounded.Share
import tachiyomi.domain.manga.model.Manga
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.eink.EinkDropdownMenu
import tachiyomi.presentation.core.components.eink.EinkMenuItem
import tachiyomi.presentation.core.components.eink.EinkPillButton
import tachiyomi.presentation.core.components.eink.HideDialogSystemBars
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.clickableNoIndication
import tachiyomi.source.local.isLocal

@Composable
fun MangaCoverDialog(
    manga: Manga,
    isCustomCover: Boolean,
    snackbarHostState: SnackbarHostState,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit,
    onEditClick: ((EditCoverAction) -> Unit)?,
    onDismissRequest: () -> Unit,
) {
    val useNewRenderer = LocalContext.current.appGraph.basePreferences.highQualityRenderer.get()
    val view = LocalView.current

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        HideDialogSystemBars()
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                EinkTitleRow(
                    title = stringResource(MR.strings.manga_cover_title),
                    navigateUp = onDismissRequest,
                    modifier = Modifier.padding(start = 32.dp, end = 32.dp, top = 20.dp),
                )
            },
            bottomBar = {
                Row(
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    EinkPillButton(
                        text = stringResource(MR.strings.action_save),
                        onClick = onSaveClick,
                        leadingIcon = MaterialSymbols.Rounded.Save,
                        height = 44.dp,
                    )
                    EinkPillButton(
                        text = stringResource(MR.strings.action_share),
                        onClick = onShareClick,
                        leadingIcon = MaterialSymbols.Rounded.Share,
                        height = 44.dp,
                    )
                    if (onEditClick != null) {
                        Box {
                            var expanded by remember { mutableStateOf(false) }
                            EinkPillButton(
                                text = stringResource(MR.strings.action_edit_cover),
                                onClick = {
                                    when {
                                        !manga.favorite && !manga.isLocal() -> {
                                            onEditClick(EditCoverAction.ADD_TO_LIBRARY)
                                        }
                                        isCustomCover -> expanded = true
                                        else -> onEditClick(EditCoverAction.EDIT)
                                    }
                                },
                                leadingIcon = MaterialSymbols.Rounded.Edit,
                                height = 44.dp,
                            )
                            EinkDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                EinkMenuItem(
                                    text = stringResource(MR.strings.action_edit),
                                    onClick = {
                                        onEditClick(EditCoverAction.EDIT)
                                        expanded = false
                                    },
                                )
                                EinkMenuItem(
                                    text = stringResource(MR.strings.action_delete),
                                    onClick = {
                                        onEditClick(EditCoverAction.DELETE)
                                        expanded = false
                                    },
                                )
                            }
                        }
                    }
                }
            },
        ) { contentPadding ->
            if (useNewRenderer) {
                val state = remember(manga) { ImageViewerState() }
                LaunchedEffect(manga) {
                    val request = ImageRequest.Builder(view.context)
                        .data(manga)
                        .size(Size.ORIGINAL)
                        .memoryCachePolicy(CachePolicy.DISABLED)
                        .newDecoder(true)
                        .build()
                    val result = view.context.imageLoader.execute(request) as? SuccessResult ?: return@LaunchedEffect
                    val res = result.image as? ImageDecoder.DecodeResultImage ?: return@LaunchedEffect
                    // Held, then freed, around the upload: its buffer alone doesn't keep
                    // the frame's native pixels alive.
                    val page = res.frame.use {
                        withContext(Dispatchers.Default) {
                            ImagePage.ImageSingle(
                                Image(
                                    res.image,
                                    res.width,
                                    res.height,
                                    createMipMaps = true,
                                    backgroundColor = 0,
                                    hdr = res.isHdr,
                                    hdrHeadroom = res.hdrHeadroom,
                                    gainmap = res.gainmap?.let {
                                        GainmapInput(
                                            pixels = it.pixels,
                                            width = it.width,
                                            height = it.height,
                                            channels = it.channels,
                                            gamma = it.gamma,
                                            minContentBoost = it.minContentBoost,
                                            maxContentBoost = it.maxContentBoost,
                                            offsetSdr = it.offsetSdr,
                                            offsetHdr = it.offsetHdr,
                                        )
                                    },
                                ),
                            )
                        }
                    }
                    state.apply {
                        fetchPage = { index ->
                            if (index == 0) page else null
                        }
                        invalidate()
                    }
                }

                ImageViewer(state = state)
                return@Scaffold
            }

            val statusBarPaddingPx = with(LocalDensity.current) { contentPadding.calculateTopPadding().roundToPx() }
            val bottomPaddingPx = with(LocalDensity.current) { contentPadding.calculateBottomPadding().roundToPx() }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickableNoIndication(onClick = onDismissRequest),
            ) {
                AndroidView(
                    factory = {
                        ReaderPageImageView(it).apply {
                            onViewClicked = onDismissRequest
                            clipToPadding = false
                            clipChildren = false
                        }
                    },
                    update = { view ->
                        val request = ImageRequest.Builder(view.context)
                            .data(manga)
                            .size(Size.ORIGINAL)
                            .memoryCachePolicy(CachePolicy.DISABLED)
                            .target { image ->
                                val drawable = image.asDrawable(view.context.resources)
                                // Copy bitmap in case it came from memory cache
                                // Because SSIV needs to thoroughly read the image
                                val copy = (drawable as? BitmapDrawable)
                                    ?.bitmap
                                    ?.copy(Bitmap.Config.HARDWARE, false)
                                    ?.toDrawable(view.context.resources)
                                    ?: drawable
                                view.setImage(copy, ReaderPageImageView.Config(zoomDuration = 500))
                            }
                            .build()
                        view.context.imageLoader.enqueue(request)

                        view.updatePadding(top = statusBarPaddingPx, bottom = bottomPaddingPx)
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
