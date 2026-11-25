package tachiyomi.presentation.core.components.eink

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Check

/**
 * A 220dp menu anchored to its trigger, outlined instead of shadowed.
 */
@Composable
fun EinkDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 4.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    // A focusable popup would make the system show its bars, so back is handled here instead
    BackHandler(enabled = expanded, onBack = onDismissRequest)
    MenuDismissOverlay(expanded = expanded, onDismissRequest = onDismissRequest)
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier.width(220.dp),
        offset = offset,
        properties = PopupProperties(focusable = false, dismissOnClickOutside = false),
        shape = RoundedCornerShape(14.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(EinkStrokeWidth, MaterialTheme.colorScheme.onSurface),
        content = content,
    )
}

/**
 * Catches the touch that closes a non-focusable menu, which would otherwise also reach the page below, so tapping
 * the menu's own button closes it instead of opening it again. Must come before the menu, to sit under it.
 */
@Composable
fun MenuDismissOverlay(expanded: Boolean, onDismissRequest: () -> Unit) {
    if (!expanded) return
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    Popup(
        popupPositionProvider = WindowOriginPositionProvider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = false, clippingEnabled = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false).consume()
                        currentOnDismiss()
                    }
                },
        )
    }
}

private object WindowOriginPositionProvider : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = IntOffset.Zero
}

@Composable
fun EinkMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    checked: Boolean? = null,
) {
    DropdownMenuItem(
        text = { Text(text = text, fontSize = 15.sp, fontWeight = FontWeight.Medium) },
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 44.dp)
            .then(if (checked != null) Modifier.semantics { selected = checked } else Modifier),
        enabled = enabled,
        leadingIcon = icon?.let { { Icon(it, contentDescription = null) } },
        trailingIcon = checked?.takeIf {
            it
        }?.let { { Icon(MaterialSymbols.Rounded.Check, contentDescription = null) } },
    )
}

@Composable
fun EinkMenuDivider() {
    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.onSurface)
}
