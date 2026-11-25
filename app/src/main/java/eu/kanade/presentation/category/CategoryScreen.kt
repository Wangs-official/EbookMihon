package eu.kanade.presentation.category

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.presentation.category.components.CategoryListItem
import eu.kanade.presentation.components.EinkTitleRow
import eu.kanade.tachiyomi.ui.category.CategoryScreenState
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Add
import tachiyomi.domain.category.model.Category
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.FastScrollLazyColumn
import tachiyomi.presentation.core.components.eink.EinkIconButton
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen

@Composable
fun CategoryScreen(
    state: CategoryScreenState.Success,
    onClickCreate: () -> Unit,
    onClickRename: (Category) -> Unit,
    onClickDelete: (Category) -> Unit,
    onChangeOrder: (Category, Int) -> Unit,
    navigateUp: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(start = 32.dp, end = 32.dp, top = 24.dp),
    ) {
        EinkTitleRow(title = stringResource(MR.strings.categories), navigateUp = navigateUp) {
            EinkIconButton(
                icon = MaterialSymbols.Rounded.Add,
                contentDescription = stringResource(MR.strings.action_add_category),
                onClick = onClickCreate,
            )
        }
        if (state.isEmpty) {
            EmptyScreen(stringRes = MR.strings.information_empty_category)
            return@Column
        }
        val categories = state.categories
        FastScrollLazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
            pagerBar = true,
        ) {
            itemsIndexed(items = categories, key = { _, category -> "category-${category.id}" }) { index, category ->
                CategoryListItem(
                    category = category,
                    position = index + 1,
                    canMoveUp = index > 0,
                    canMoveDown = index < categories.lastIndex,
                    onRename = { onClickRename(category) },
                    onMoveUp = { onChangeOrder(category, index - 1) },
                    onMoveDown = { onChangeOrder(category, index + 1) },
                    onDelete = { onClickDelete(category) },
                )
            }
            item {
                Text(
                    text = stringResource(MR.strings.category_edit_hint),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 14.dp),
                )
            }
        }
    }
}
