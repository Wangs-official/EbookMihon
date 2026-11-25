package eu.kanade.tachiyomi.ui.deeplink

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import eu.kanade.presentation.components.EinkTitleRow
import eu.kanade.tachiyomi.ui.reader.ReaderActivity
import mihon.core.navigation.GlobalSearchRoute
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.eink.EinkLoadingIndicator
import tachiyomi.presentation.core.components.eink.EinkPillButton
import tachiyomi.presentation.core.components.eink.EinkRow
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun DeepLinkScreen(query: String) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current

    val viewModel = assistedMetroViewModel<DeepLinkViewModel, DeepLinkViewModel.Factory> { create(query = query) }
    val state by viewModel.state.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(start = 32.dp, end = 32.dp, top = 24.dp, bottom = 24.dp),
    ) {
        EinkTitleRow(title = stringResource(MR.strings.deep_link_title), navigateUp = navigator::pop)
        Text(
            text = stringResource(MR.strings.deep_link_resolving),
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp, bottom = 8.dp),
        )
        EinkRow(title = query, minHeight = 64.dp) {
            EinkLoadingIndicator(modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.weight(1f))
        EinkPillButton(
            text = stringResource(MR.strings.action_cancel),
            onClick = navigator::pop,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    LaunchedEffect(state) {
        when (val result = state) {
            is DeepLinkViewModel.State.Loading -> Unit
            is DeepLinkViewModel.State.NoResults -> navigator.replace(GlobalSearchRoute(query))
            is DeepLinkViewModel.State.Result -> {
                if (result.chapterId == null) {
                    navigator.replace(MangaRoute(result.manga.id, true))
                } else {
                    navigator.pop()
                    ReaderActivity.newIntent(context, result.manga.id, result.chapterId)
                        .also(context::startActivity)
                }
            }
        }
    }
}
