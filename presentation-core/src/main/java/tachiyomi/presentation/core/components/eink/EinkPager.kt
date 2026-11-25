package tachiyomi.presentation.core.components.eink

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.KeyboardArrowLeft
import mihon.icons.materialsymbols.rounded.KeyboardArrowRight
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.eink.AlertDialog
import tachiyomi.presentation.core.components.eink.TextButton
import tachiyomi.presentation.core.i18n.stringResource

/**
 * Splits a list into fixed-size pages, as e-ink lists page instead of scroll.
 */
@Stable
class Pagination internal constructor(
    pageState: MutableIntState,
    val pageSize: Int,
    val itemCount: Int,
) {
    private var page by pageState

    val pageCount: Int = ((itemCount + pageSize - 1) / pageSize).coerceAtLeast(1)

    /** Zero-based, kept within [pageCount] when the list shrinks. */
    val currentPage: Int get() = page.coerceIn(0, pageCount - 1)

    val hasPrevious: Boolean get() = currentPage > 0

    val hasNext: Boolean get() = currentPage < pageCount - 1

    val range: IntRange get() = (currentPage * pageSize) until minOf(itemCount, (currentPage + 1) * pageSize)

    fun <T> pageOf(items: List<T>): List<T> {
        val from = range.first.coerceAtMost(items.size)
        return items.subList(from, (range.last + 1).coerceIn(from, items.size))
    }

    fun goTo(page: Int) {
        this.page = page.coerceIn(0, pageCount - 1)
    }

    fun previous(): Boolean = hasPrevious.also { if (it) goTo(currentPage - 1) }

    fun next(): Boolean = hasNext.also { if (it) goTo(currentPage + 1) }
}

@Composable
fun rememberPagination(itemCount: Int, pageSize: Int, key: Any? = null): Pagination {
    val page = rememberSaveable(key) { mutableIntStateOf(0) }
    return remember(page, itemCount, pageSize) { Pagination(page, pageSize, itemCount) }
}

/**
 * Routes hardware page keys, such as the volume keys, to the most recently shown pager.
 */
class PageKeyDispatcher {
    private val handlers = mutableStateListOf<(forward: Boolean) -> Boolean>()

    fun dispatch(forward: Boolean): Boolean = handlers.lastOrNull()?.invoke(forward) ?: false

    internal fun register(handler: (Boolean) -> Boolean): () -> Unit {
        handlers.add(handler)
        return { handlers.remove(handler) }
    }
}

val LocalPageKeyDispatcher = staticCompositionLocalOf<PageKeyDispatcher?> { null }

/**
 * Lets the page keys turn [pagination]'s pages while this is in composition.
 */
@Composable
fun PageKeyHandler(pagination: Pagination) {
    val dispatcher = LocalPageKeyDispatcher.current ?: return
    val current by rememberUpdatedState(pagination)
    DisposableEffect(dispatcher) {
        val unregister = dispatcher.register { forward -> if (forward) current.next() else current.previous() }
        onDispose { unregister() }
    }
}

/**
 * Previous button, page number and next button. Tapping the page number opens a page picker.
 */
@Composable
fun EinkPagerBar(
    pagination: Pagination,
    modifier: Modifier = Modifier,
) {
    PageKeyHandler(pagination)
    var showJump by remember { mutableStateOf(false) }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EinkPillButton(
            text = stringResource(MR.strings.pager_previous),
            onClick = { pagination.previous() },
            enabled = pagination.hasPrevious,
            height = 44.dp,
            leadingIcon = MaterialSymbols.Rounded.KeyboardArrowLeft,
        )
        Box(
            modifier = Modifier
                .height(44.dp)
                .clickable(enabled = pagination.pageCount > 1, role = Role.Button) { showJump = true }
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            val number = (pagination.currentPage + 1).toString()
            val text = stringResource(MR.strings.pager_position, number, pagination.pageCount)
            Text(
                text = buildAnnotatedString {
                    append(text)
                    val start = text.indexOf(number)
                    if (start >= 0) addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, start + number.length)
                },
                fontSize = 15.sp,
            )
        }
        EinkPillButton(
            text = stringResource(MR.strings.pager_next),
            onClick = { pagination.next() },
            enabled = pagination.hasNext,
            height = 44.dp,
            trailingIcon = MaterialSymbols.Rounded.KeyboardArrowRight,
        )
    }
    if (showJump) {
        PageJumpDialog(
            pagination = pagination,
            onDismissRequest = { showJump = false },
        )
    }
}

/**
 * The compact pager at the end of a list header: two 36dp buttons around the page number.
 */
@Composable
fun EinkHeaderPager(
    pagination: Pagination,
    modifier: Modifier = Modifier,
) {
    PageKeyHandler(pagination)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EinkIconButton(
            icon = MaterialSymbols.Rounded.KeyboardArrowLeft,
            contentDescription = stringResource(MR.strings.pager_previous),
            onClick = { pagination.previous() },
            enabled = pagination.hasPrevious,
            small = true,
        )
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append((pagination.currentPage + 1).toString()) }
                append(" / ${pagination.pageCount}")
            },
            fontSize = 13.sp,
        )
        EinkIconButton(
            icon = MaterialSymbols.Rounded.KeyboardArrowRight,
            contentDescription = stringResource(MR.strings.pager_next),
            onClick = { pagination.next() },
            enabled = pagination.hasNext,
            small = true,
        )
    }
}

@Composable
private fun PageJumpDialog(
    pagination: Pagination,
    onDismissRequest: () -> Unit,
) {
    var input by remember { mutableStateOf((pagination.currentPage + 1).toString()) }
    val target = input.toIntOrNull()?.takeIf { it in 1..pagination.pageCount }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(stringResource(MR.strings.pager_jump)) },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { value -> input = value.filter(Char::isDigit).take(6) },
                label = { Text(stringResource(MR.strings.pager_jump_range, pagination.pageCount)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        },
        confirmButton = {
            TextButton(
                enabled = target != null,
                onClick = {
                    target?.let { pagination.goTo(it - 1) }
                    onDismissRequest()
                },
            ) {
                Text(stringResource(MR.strings.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(MR.strings.action_cancel))
            }
        },
    )
}
