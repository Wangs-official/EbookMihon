package eu.kanade.presentation.browse.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.library.components.MangaComfortableGridItem
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.manga.model.MangaCover
import tachiyomi.domain.manga.model.asMangaCover
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun GlobalSearchCardRow(
    titles: List<Manga>,
    getManga: @Composable (Manga) -> State<Manga>,
    onClick: (Manga) -> Unit,
    onLongClick: (Manga) -> Unit,
) {
    if (titles.isEmpty()) {
        EmptyResultItem()
        return
    }

    // One fixed row instead of a sideways scroll: the source's own page has the rest
    BoxWithConstraints(modifier = Modifier.padding(start = 32.dp, end = 32.dp, top = 10.dp)) {
        val columns = ((maxWidth + CardGap) / (CardWidth + CardGap)).toInt().coerceAtLeast(1)
        Row(horizontalArrangement = Arrangement.spacedBy(CardGap)) {
            titles.take(columns).forEach {
                val title by getManga(it)
                Box(modifier = Modifier.weight(1f)) {
                    MangaItem(
                        title = title.title,
                        cover = title.asMangaCover(),
                        isFavorite = title.favorite,
                        onClick = { onClick(title) },
                        onLongClick = { onLongClick(title) },
                    )
                }
            }
            repeat(columns - titles.size.coerceAtMost(columns)) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun MangaItem(
    title: String,
    cover: MangaCover,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Box {
        MangaComfortableGridItem(
            title = title,
            titleMaxLines = 3,
            coverData = cover,
            coverBadgeStart = {
                InLibraryBadge(enabled = isFavorite)
            },
            onClick = onClick,
            onLongClick = onLongClick,
        )
    }
}

@Composable
private fun EmptyResultItem() {
    Text(
        text = stringResource(MR.strings.no_results_found),
        modifier = Modifier
            .padding(
                horizontal = MaterialTheme.padding.medium,
                vertical = MaterialTheme.padding.small,
            ),
    )
}

private val CardWidth = 96.dp
private val CardGap = 12.dp
