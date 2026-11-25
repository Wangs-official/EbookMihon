package tachiyomi.presentation.core.components.eink

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.KeyboardArrowLeft
import mihon.icons.materialsymbols.rounded.KeyboardArrowRight
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import kotlin.math.abs

/**
 * True when scrollable content turns whole pages instead of scrolling, as on e-readers: a swipe or a page key
 * jumps a page at once and dragging doesn't move the content.
 */
val LocalPagedScrolling = staticCompositionLocalOf { false }

/**
 * Moves a scroll container by one screenful.
 */
fun interface PageScroller {
    suspend fun page(forward: Boolean)
}

/**
 * Pages so the first item of the next page is the one cut off at the bottom, or the one after the last
 * whole item.
 */
private class LazyListPageScroller(private val state: LazyListState) : PageScroller {
    override suspend fun page(forward: Boolean) {
        val info = state.layoutInfo
        val viewportEnd = info.viewportEndOffset - info.afterContentPadding
        val viewport = (viewportEnd - info.viewportStartOffset - info.beforeContentPadding).toFloat()
        if (forward) {
            val last = info.visibleItemsInfo.lastOrNull() ?: return
            val target = if (last.offset + last.size > viewportEnd) last.index else last.index + 1
            when {
                target >= info.totalItemsCount -> state.scrollBy(viewport)
                // A single item taller than the screen
                target == state.firstVisibleItemIndex -> state.scrollBy(viewport)
                else -> state.scrollToItem(target)
            }
        } else {
            state.scrollBy(-viewport)
            if (state.firstVisibleItemScrollOffset > 0 && state.canScrollBackward) {
                state.scrollToItem(state.firstVisibleItemIndex + 1)
            }
        }
    }
}

private class LazyGridPageScroller(private val state: LazyGridState) : PageScroller {
    override suspend fun page(forward: Boolean) {
        val info = state.layoutInfo
        val viewportEnd = info.viewportEndOffset - info.afterContentPadding
        val viewport = (viewportEnd - info.viewportStartOffset - info.beforeContentPadding).toFloat()
        if (forward) {
            val last = info.visibleItemsInfo.lastOrNull() ?: return
            val cutOff = last.offset.y + last.size.height > viewportEnd
            val target = if (cutOff) {
                info.visibleItemsInfo.first { it.row == last.row }.index
            } else {
                last.index + 1
            }
            when {
                target >= info.totalItemsCount -> state.scrollBy(viewport)
                target == state.firstVisibleItemIndex -> state.scrollBy(viewport)
                else -> state.scrollToItem(target)
            }
        } else {
            state.scrollBy(-viewport)
            val first = state.layoutInfo.visibleItemsInfo.firstOrNull() ?: return
            if (first.offset.y < 0 && state.canScrollBackward) {
                state.layoutInfo.visibleItemsInfo.firstOrNull { it.row > first.row }
                    ?.let { state.scrollToItem(it.index) }
            }
        }
    }
}

private class ScrollStatePageScroller(private val state: ScrollState) : PageScroller {
    override suspend fun page(forward: Boolean) {
        val step = state.viewportSize
        state.scrollTo(state.value + if (forward) step else -step)
    }
}

@Composable
fun Modifier.pagedScroll(state: LazyListState): Modifier =
    pagedScroll(remember(state) { LazyListPageScroller(state) })

@Composable
fun Modifier.pagedScroll(state: LazyGridState): Modifier =
    pagedScroll(remember(state) { LazyGridPageScroller(state) })

/**
 * [verticalScroll] that turns pages instead while [LocalPagedScrolling] is on.
 */
@Composable
fun Modifier.einkVerticalScroll(state: ScrollState, enabled: Boolean = true): Modifier {
    val paged = LocalPagedScrolling.current
    return this
        .then(if (enabled) Modifier.pagedScroll(remember(state) { ScrollStatePageScroller(state) }) else Modifier)
        .verticalScroll(state, enabled = enabled && !paged)
}

/**
 * Turns a page on a vertical swipe and on the page keys while [LocalPagedScrolling] is on. Pair with the
 * container's own scrolling turned off, so dragging doesn't move the content.
 */
@Composable
fun Modifier.pagedScroll(scroller: PageScroller): Modifier {
    if (!LocalPagedScrolling.current) return this
    val scope = rememberCoroutineScope()
    val current by rememberUpdatedState(scroller)

    LocalPageKeyDispatcher.current?.let { dispatcher ->
        DisposableEffect(dispatcher) {
            val unregister = dispatcher.register { forward ->
                scope.launch { current.page(forward) }
                true
            }
            onDispose { unregister() }
        }
    }

    return pageSwipe { forward -> scope.launch { current.page(forward) } }
}

/**
 * Turns a swipe in either direction into a page turn, like an e-reader: up or left for the next page, down or
 * right for the previous one.
 */
@Composable
fun Modifier.pageSwipe(onPage: (forward: Boolean) -> Unit): Modifier {
    val current by rememberUpdatedState(onPage)
    val threshold = with(LocalDensity.current) { SwipeThreshold.toPx() }
    return this.pointerInput(Unit) {
        var total = Offset.Zero
        detectDragGestures(
            onDragStart = { total = Offset.Zero },
            onDragEnd = {
                val vertical = abs(total.y) >= abs(total.x)
                val distance = if (vertical) total.y else total.x
                if (abs(distance) > threshold) current(distance < 0)
            },
        ) { change, dragAmount ->
            change.consume()
            total += dragAmount
        }
    }
}

private val SwipeThreshold = 48.dp

/**
 * Previous and next buttons around the page number of a paged list, for screens that show their position.
 * The page count is estimated from how many items fit on the current page.
 */
@Composable
fun EinkListPagerBar(state: LazyListState, modifier: Modifier = Modifier) {
    if (!LocalPagedScrolling.current) return
    val scope = rememberCoroutineScope()
    val scroller = remember(state) { LazyListPageScroller(state) }
    val info = state.layoutInfo
    val perPage = info.visibleItemsInfo.size.coerceAtLeast(1)
    val pageCount = ((info.totalItemsCount + perPage - 1) / perPage).coerceAtLeast(1)
    val lastIndex = info.visibleItemsInfo.lastOrNull()?.index ?: 0
    val page = if (!state.canScrollForward) pageCount else ((lastIndex + 1) / perPage).coerceIn(1, pageCount)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EinkPillButton(
            text = stringResource(MR.strings.pager_previous),
            onClick = { scope.launch { scroller.page(forward = false) } },
            enabled = state.canScrollBackward,
            height = 44.dp,
            leadingIcon = MaterialSymbols.Rounded.KeyboardArrowLeft,
        )
        Text(
            text = stringResource(MR.strings.pager_position, page.toString(), pageCount),
            fontSize = 15.sp,
        )
        EinkPillButton(
            text = stringResource(MR.strings.pager_next),
            onClick = { scope.launch { scroller.page(forward = true) } },
            enabled = state.canScrollForward,
            height = 44.dp,
            trailingIcon = MaterialSymbols.Rounded.KeyboardArrowRight,
        )
    }
}
