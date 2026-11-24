package tachiyomi.presentation.core.components.eink

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tachiyomi.presentation.core.theme.disabledContent

/**
 * A 36dp filter chip, filled when selected.
 */
@Composable
fun EinkChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EinkPill(
        onClick = onClick,
        modifier = modifier.semantics { this.selected = selected },
        filled = selected,
        height = 36.dp,
    ) {
        Text(text = text, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

/**
 * A 52 × 30dp switch, filled when on. Pass a null [onCheckedChange] when the parent row handles the toggle.
 */
@Composable
fun EinkSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val stroke = if (enabled) colors.onSurface else colors.outlineVariant
    val track = when {
        !checked -> colors.surface
        enabled -> colors.onSurface
        else -> colors.outlineVariant
    }
    val toggle = if (onCheckedChange != null) {
        Modifier.toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .size(width = 52.dp, height = 30.dp)
            .clip(CircleShape)
            .background(track)
            .border(EinkStrokeWidth, stroke, CircleShape)
            .then(toggle),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = if (checked) 25.dp else 3.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(colors.surface)
                .border(EinkStrokeWidth, if (checked) colors.surface else stroke, CircleShape),
        )
    }
}

/**
 * A row of mutually exclusive options, 34dp high, such as the any / only / exclude filter states.
 */
@Composable
fun EinkSegmented(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .height(34.dp)
            .clip(CircleShape)
            .border(EinkStrokeWidth, if (enabled) colors.onSurface else colors.outlineVariant, CircleShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEachIndexed { index, option ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(if (selected) colors.onSurface else colors.surface)
                    .selectable(
                        selected = selected,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { onSelect(index) },
                    )
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    color = when {
                        !enabled -> colors.disabledContent
                        selected -> colors.surface
                        else -> colors.onSurface
                    },
                )
            }
        }
    }
}
