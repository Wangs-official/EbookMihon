package tachiyomi.presentation.core.components.eink

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Material's filled button drawn as a black e-ink pill. Takes the place of the Material one through its import.
 */
@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    EinkPill(onClick = onClick, modifier = modifier, filled = true, enabled = enabled, content = content)
}

/**
 * Material's outlined button drawn as an outlined e-ink pill. Takes the place of the Material one through its
 * import.
 */
@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    EinkPill(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
}

/**
 * Material's text button drawn as a low outlined e-ink pill, so dialog actions read as buttons. Takes the place
 * of the Material one through its import.
 */
@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    EinkPill(onClick = onClick, modifier = modifier, enabled = enabled, height = 40.dp, content = content)
}
