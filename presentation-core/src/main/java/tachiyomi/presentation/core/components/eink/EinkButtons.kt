package tachiyomi.presentation.core.components.eink

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tachiyomi.presentation.core.theme.disabledContent

val EinkStrokeWidth = 1.5.dp

/**
 * A circular outlined icon button, 44dp or 36dp when [small] for inline header controls.
 */
@Composable
fun EinkIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    small: Boolean = false,
    enabled: Boolean = true,
    selected: Boolean = false,
) {
    val size = if (small) 36.dp else 44.dp
    val colors = MaterialTheme.colorScheme
    val content = when {
        !enabled -> colors.disabledContent
        selected -> colors.surface
        else -> colors.onSurface
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (selected) colors.onSurface else colors.surface)
            .border(EinkStrokeWidth, if (enabled) colors.onSurface else colors.outlineVariant, CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = content,
            modifier = Modifier.size(if (small) 18.dp else 22.dp),
        )
    }
}

/**
 * A pill button: filled for the primary action, outlined otherwise.
 */
@Composable
fun EinkPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
) {
    EinkPill(
        onClick = onClick,
        modifier = modifier,
        filled = primary,
        enabled = enabled,
        height = height,
        horizontalPadding = if (height >= 48.dp) 24.dp else 16.dp,
    ) {
        leadingIcon?.let { Icon(it, contentDescription = null, modifier = Modifier.size(18.dp)) }
        Text(text = text, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1)
        trailingIcon?.let { Icon(it, contentDescription = null, modifier = Modifier.size(18.dp)) }
    }
}

/**
 * The shared pill container behind buttons and chips.
 */
@Composable
fun EinkPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    horizontalPadding: Dp = 16.dp,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = CircleShape
    val background = if (filled && enabled) colors.onSurface else colors.surface
    val contentColor = when {
        !enabled -> colors.disabledContent
        filled -> colors.surface
        else -> colors.onSurface
    }
    val border = BorderStroke(EinkStrokeWidth, if (enabled) colors.onSurface else colors.outlineVariant)
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Row(
            modifier = modifier
                .height(height)
                .clip(shape)
                .background(background)
                .border(border, shape)
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                .padding(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}
