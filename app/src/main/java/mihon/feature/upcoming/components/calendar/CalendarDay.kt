package mihon.feature.upcoming.components.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.eink.EinkStrokeWidth
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.disabledContent
import kotlin.time.Clock

private const val MAX_EVENTS = 3

@Composable
fun CalendarDay(
    date: LocalDate,
    events: Int,
    onDayClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }
    val colors = MaterialTheme.colorScheme
    val isToday = today == date
    val shape = RoundedCornerShape(10.dp)
    val content = when {
        isToday -> colors.surface
        date < today -> colors.disabledContent
        else -> colors.onSurface
    }
    Column(
        modifier = modifier
            .padding(2.dp)
            .height(52.dp)
            .clip(shape)
            .background(if (isToday) colors.onSurface else colors.surface)
            .then(if (events > 0) Modifier.border(EinkStrokeWidth, colors.onSurface, shape) else Modifier)
            .clickable(onClick = onDayClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = date.day.toString(),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = content,
        )
        if (events > 0) {
            Text(
                text = stringResource(MR.strings.upcoming_day_count, events),
                fontSize = 10.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.Bold,
                color = content,
            )
        }
    }
}
