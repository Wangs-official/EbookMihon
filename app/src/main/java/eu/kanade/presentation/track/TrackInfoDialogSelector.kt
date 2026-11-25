package eu.kanade.presentation.track

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.icerock.moko.resources.StringResource
import eu.kanade.presentation.theme.TachiyomiPreviewTheme
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.FastScrollLazyColumn
import tachiyomi.presentation.core.components.eink.EinkPillButton
import tachiyomi.presentation.core.components.eink.EinkStrokeWidth
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.TitleFontFamily
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun TrackStatusSelector(
    selection: Long,
    onSelectionChange: (Long) -> Unit,
    selections: Map<Long, StringResource?>,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    BaseSelector(
        title = stringResource(MR.strings.status),
        content = {
            FastScrollLazyColumn(pagerBar = true) {
                selections.forEach { (key, value) ->
                    item {
                        RadioRow(
                            text = value?.let { stringResource(it) } ?: "",
                            selected = selection == key,
                            onClick = { onSelectionChange(key) },
                        )
                    }
                }
            }
        },
        onConfirm = onConfirm,
        onDismissRequest = onDismissRequest,
    )
}

/**
 * A number field with step buttons instead of a wheel, which only works by scrolling.
 */
@Composable
fun TrackChapterSelector(
    selection: Int,
    onSelectionChange: (Int) -> Unit,
    range: Iterable<Int>,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    val values = remember(range) { range.toList() }
    val min = values.firstOrNull() ?: 0
    val max = values.lastOrNull() ?: 0
    var text by remember(selection) { mutableStateOf(selection.toString()) }
    fun set(value: Int) {
        val clamped = value.coerceIn(min, max)
        text = clamped.toString()
        onSelectionChange(clamped)
    }
    BaseSelector(
        title = stringResource(MR.strings.chapters),
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { value ->
                        text = value.filter(Char::isDigit).take(6)
                        text.toIntOrNull()?.let { onSelectionChange(it.coerceIn(min, max)) }
                    },
                    label = { Text(stringResource(MR.strings.track_chapter_read_to)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val current = text.toIntOrNull() ?: selection
                    EinkPillButton(
                        text = stringResource(MR.strings.track_chapter_minus_one),
                        onClick = { set(current - 1) },
                        enabled = current > min,
                        height = 44.dp,
                    )
                    EinkPillButton(
                        text = stringResource(MR.strings.track_chapter_plus_one),
                        onClick = { set(current + 1) },
                        enabled = current < max,
                        height = 44.dp,
                    )
                    EinkPillButton(
                        text = stringResource(MR.strings.track_chapter_latest),
                        onClick = { set(max) },
                        height = 44.dp,
                    )
                }
            }
        },
        onConfirm = onConfirm,
        onDismissRequest = onDismissRequest,
    )
}

@Composable
fun TrackScoreSelector(
    selection: String,
    onSelectionChange: (String) -> Unit,
    selections: List<String>,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    BaseSelector(
        title = stringResource(MR.strings.score),
        content = {
            FastScrollLazyColumn(pagerBar = true) {
                items(selections) { score ->
                    RadioRow(
                        text = score,
                        selected = score == selection,
                        onClick = { onSelectionChange(score) },
                    )
                }
            }
        },
        onConfirm = onConfirm,
        onDismissRequest = onDismissRequest,
    )
}

/**
 * The date is typed rather than picked from a calendar, whose months change by swiping.
 */
@Composable
fun TrackDateSelector(
    title: String,
    initialSelectedDateMillis: Long,
    selectableDates: SelectableDates,
    onConfirm: (Long) -> Unit,
    onRemove: (() -> Unit)?,
    onDismissRequest: () -> Unit,
) {
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialSelectedDateMillis,
        selectableDates = selectableDates,
        initialDisplayMode = DisplayMode.Input,
    )
    BaseSelector(
        title = title,
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                DatePicker(
                    state = pickerState,
                    title = null,
                    headline = null,
                    showModeToggle = false,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val today = remember {
                        LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
                    }
                    EinkPillButton(
                        text = stringResource(MR.strings.track_date_today),
                        onClick = { pickerState.selectedDateMillis = today },
                        enabled = selectableDates.isSelectableDate(today),
                        height = 44.dp,
                    )
                    if (onRemove != null) {
                        EinkPillButton(
                            text = stringResource(MR.strings.track_date_remove),
                            onClick = onRemove,
                            height = 44.dp,
                        )
                    }
                }
            }
        },
        canConfirm = pickerState.selectedDateMillis != null,
        onConfirm = { pickerState.selectedDateMillis?.let(onConfirm) },
        onDismissRequest = onDismissRequest,
    )
}

@Composable
private fun RadioRow(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .border(EinkStrokeWidth, colors.onSurface, CircleShape)
                    .padding(4.dp),
            ) {
                if (selected) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.onSurface, CircleShape),
                    )
                }
            }
            Text(
                text = text,
                fontSize = 15.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
        }
        HorizontalDivider(thickness = 1.dp, color = colors.onSurface)
    }
}

/**
 * A page with a serif title over its content and a confirm pill at the bottom, shown in the tracking sheet.
 */
@Composable
private fun BaseSelector(
    title: String,
    content: @Composable BoxScope.() -> Unit,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    canConfirm: Boolean = true,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 8.dp),
    ) {
        Text(
            text = title,
            fontFamily = TitleFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            modifier = Modifier.padding(bottom = 12.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            content = content,
        )
        Row(
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            EinkPillButton(
                text = stringResource(MR.strings.action_cancel),
                onClick = onDismissRequest,
                modifier = Modifier.weight(1f),
            )
            EinkPillButton(
                text = stringResource(MR.strings.action_ok),
                onClick = onConfirm,
                primary = true,
                enabled = canConfirm,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun TrackStatusSelectorPreviews() {
    TachiyomiPreviewTheme {
        Surface {
            TrackStatusSelector(
                selection = 1,
                onSelectionChange = {},
                selections = mapOf(
                    // Anilist values
                    1L to MR.strings.reading,
                    2L to MR.strings.plan_to_read,
                    3L to MR.strings.completed,
                    4L to MR.strings.on_hold,
                    5L to MR.strings.dropped,
                    6L to MR.strings.repeating,
                ),
                onConfirm = {},
                onDismissRequest = {},
            )
        }
    }
}
