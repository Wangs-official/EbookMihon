package eu.kanade.tachiyomi.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.components.EinkTitleRow
import eu.kanade.presentation.more.stats.StatsScreenContent
import eu.kanade.presentation.more.stats.StatsScreenState
import mihon.core.navigation.LocalNavigator
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.eink.einkVerticalScroll
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.LoadingScreen

/**
 * Pass a null [navigateUp] when shown as a tab.
 */
@Composable
fun StatsScreen(
    navigateUp: (() -> Unit)? = LocalNavigator.current::pop,
) {
    val viewModel = metroViewModel<StatsViewModel>()
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(start = 32.dp, end = 32.dp, top = 24.dp),
    ) {
        EinkTitleRow(title = stringResource(MR.strings.label_stats), navigateUp = navigateUp)
        when (val current = state) {
            StatsScreenState.Loading -> LoadingScreen()
            is StatsScreenState.Success -> StatsScreenContent(
                state = current,
                modifier = Modifier
                    .einkVerticalScroll(rememberScrollState())
                    .padding(top = 16.dp, bottom = 16.dp),
            )
        }
    }
}
