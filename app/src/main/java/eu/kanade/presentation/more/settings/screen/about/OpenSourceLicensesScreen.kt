package eu.kanade.presentation.more.settings.screen.about

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import eu.kanade.presentation.components.AppBar
import eu.kanade.tachiyomi.R
import mihon.core.navigation.LocalNavigator
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.FastScrollLazyColumn
import tachiyomi.presentation.core.components.eink.EinkNavRow
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun OpenSourceLicensesScreen() {
    val navigator = LocalNavigator.current
    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.licenses),
                navigateUp = navigator::pop,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        val libraries by produceLibraries(R.raw.aboutlibraries)
        val uriHandler = LocalUriHandler.current
        // A paged list of rows instead of the library's cards and sheets
        FastScrollLazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            pagerBar = true,
        ) {
            items(libraries?.libraries.orEmpty(), key = { it.uniqueId }) { library ->
                val link = library.licenses.firstNotNullOfOrNull { it.url } ?: library.website
                EinkNavRow(
                    title = library.name,
                    subtitle = library.licenses.joinToString { it.name },
                    onClick = { link?.let(uriHandler::openUri) },
                    enabled = link != null,
                    modifier = Modifier.padding(horizontal = 32.dp),
                )
            }
        }
    }
}
