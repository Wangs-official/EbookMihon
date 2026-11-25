package eu.kanade.presentation.more.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.presentation.more.stats.data.StatsData
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.eink.EinkStrokeWidth
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.TitleFontFamily
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun StatsScreenContent(
    state: StatsScreenState.Success,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        OverviewCard(state.overview)
        ChapterCard(state.chapters)
        TitlesCard(state.titles)
        TrackerCard(state.trackers)
    }
}

@Composable
private fun OverviewCard(data: StatsData.Overview) {
    val colors = MaterialTheme.colorScheme
    val totalMinutes = data.totalReadDuration / 60_000
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.onSurface)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stringResource(MR.strings.label_read_duration), fontSize = 13.sp, color = colors.surface)
            Row(
                modifier = Modifier.padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                SerifNumber((totalMinutes / 60).toString(), 60, colors.surface)
                Text(
                    text = stringResource(MR.strings.stats_duration_rest, (totalMinutes % 60).toInt()),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.surface,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(1.dp)
                .background(colors.surface),
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OverviewCount(data.libraryMangaCount, stringResource(MR.strings.in_library))
            OverviewCount(data.completedMangaCount, stringResource(MR.strings.label_completed_titles))
        }
    }
}

@Composable
private fun OverviewCount(count: Int, label: String) {
    val color = MaterialTheme.colorScheme.surface
    Column {
        Row(verticalAlignment = Alignment.Bottom) {
            SerifNumber(count.toString(), 22, color)
            Text(
                text = stringResource(MR.strings.stats_titles_unit),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = color,
                modifier = Modifier.padding(start = 3.dp, bottom = 2.dp),
            )
        }
        Text(text = label, fontSize = 12.sp, color = color)
    }
}

@Composable
private fun ChapterCard(data: StatsData.Chapters) {
    Card {
        CardCaption(
            title = stringResource(MR.strings.chapters),
            summary = stringResource(MR.strings.stats_chapters_total, data.totalChapterCount),
        )
        ChapterBar(stringResource(MR.strings.label_read_chapters), data.readChapterCount, data.totalChapterCount)
        ChapterBar(stringResource(MR.strings.label_downloaded), data.downloadCount, data.totalChapterCount)
    }
}

@Composable
private fun ChapterBar(label: String, count: Int, total: Int) {
    val colors = MaterialTheme.colorScheme
    val fraction = if (total > 0) (count.toFloat() / total).coerceIn(0f, 1f) else 0f
    val percent = "${(fraction * 100).roundToInt()}%"
    Column(modifier = Modifier.padding(top = 12.dp)) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(text = label, fontSize = 14.sp, modifier = Modifier.weight(1f))
            SerifNumber(count.toString(), 18, colors.onSurface)
            Text(
                text = percent,
                fontSize = 12.sp,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
            )
        }
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .border(EinkStrokeWidth, colors.onSurface, RoundedCornerShape(5.dp))
                .semantics { contentDescription = "$label $count, $percent" },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .background(colors.onSurface),
            )
        }
    }
}

@Composable
private fun TitlesCard(data: StatsData.Titles) {
    Card(verticalPadding = 4.dp) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            MiniStat(data.startedMangaCount, stringResource(MR.strings.label_started), first = true)
            MiniStat(data.globalUpdateItemCount, stringResource(MR.strings.label_titles_in_global_update))
            MiniStat(data.localMangaCount, stringResource(MR.strings.label_local))
        }
    }
}

@Composable
private fun RowScope.MiniStat(count: Int, label: String, first: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    if (!first) {
        Box(
            modifier = Modifier
                .padding(vertical = 12.dp)
                .fillMaxHeight()
                .width(1.dp)
                .background(colors.onSurface),
        )
    }
    Column(
        modifier = Modifier
            .weight(1f)
            .padding(start = if (first) 0.dp else 16.dp, top = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        SerifNumber(count.toString(), 22, colors.onSurface)
        Text(text = label, fontSize = 12.sp, color = colors.onSurfaceVariant, maxLines = 1)
    }
}

@Composable
private fun TrackerCard(data: StatsData.Trackers) {
    val colors = MaterialTheme.colorScheme
    val hasScore = data.trackedTitleCount > 0 && !data.meanScore.isNaN()
    Card {
        CardCaption(
            title = stringResource(MR.strings.label_tracker_section),
            summary = stringResource(MR.strings.stats_tracker_summary, data.trackedTitleCount, data.trackerCount),
        )
        Row(
            modifier = Modifier.padding(top = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(modifier = Modifier.widthIn(min = 92.dp), verticalAlignment = Alignment.Bottom) {
                SerifNumber(
                    // All other numbers are localized in English
                    if (hasScore) {
                        "%.1f".format(
                            Locale.ENGLISH,
                            data.meanScore,
                        )
                    } else {
                        stringResource(MR.strings.not_applicable)
                    },
                    34,
                    colors.onSurface,
                )
                Text(
                    text = "/ 10",
                    fontSize = 13.sp,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, bottom = 3.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                val filled = if (hasScore) data.meanScore.roundToInt().coerceIn(0, 10) else 0
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(10) { index ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(12.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .border(EinkStrokeWidth, colors.onSurface, RoundedCornerShape(3.dp))
                                .background(if (index < filled) colors.onSurface else colors.surface),
                        )
                    }
                }
                Text(
                    text = stringResource(MR.strings.label_mean_score),
                    fontSize = 12.sp,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun Card(verticalPadding: Dp = 16.dp, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(EinkStrokeWidth, MaterialTheme.colorScheme.onSurface, RoundedCornerShape(18.dp))
            .padding(horizontal = 20.dp, vertical = verticalPadding),
        content = content,
    )
}

@Composable
private fun CardCaption(title: String, summary: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = title, fontFamily = TitleFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(Modifier.weight(1f))
        Text(text = summary, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SerifNumber(text: String, size: Int, color: Color) {
    Text(
        text = text,
        fontFamily = TitleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = size.sp,
        lineHeight = size.sp,
        color = color,
    )
}
