package tachiyomi.presentation.core.components.eink

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.HourglassEmpty
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

/**
 * A still hourglass in place of a spinner, which would redraw the panel continuously.
 */
@Composable
fun EinkLoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current,
) {
    Icon(
        imageVector = MaterialSymbols.Rounded.HourglassEmpty,
        contentDescription = stringResource(MR.strings.loading),
        tint = color,
        modifier = modifier.size(24.dp),
    )
}

/**
 * The hourglass over a "loading" label, for whole screens.
 */
@Composable
fun EinkLoadingLabel(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = MaterialSymbols.Rounded.HourglassEmpty,
            contentDescription = null,
            modifier = Modifier.size(32.dp),
        )
        Text(text = stringResource(MR.strings.loading), fontSize = 15.sp)
    }
}
