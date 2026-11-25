package eu.kanade.presentation.more

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.EinkTitleRow
import eu.kanade.tachiyomi.ui.more.DownloadQueueState
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ChromeReaderMode
import mihon.icons.materialsymbols.automirroredrounded.Help
import mihon.icons.materialsymbols.automirroredrounded.Label
import mihon.icons.materialsymbols.rounded.CloudOff
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.Eyeglasses2
import mihon.icons.materialsymbols.rounded.Info
import mihon.icons.materialsymbols.rounded.Settings
import mihon.icons.materialsymbols.rounded.Storage
import mihon.icons.materialsymbols.roundedfilled.VolunteerActivism
import tachiyomi.core.common.Constants
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.eink.EinkGroupHeader
import tachiyomi.presentation.core.components.eink.EinkNavRow
import tachiyomi.presentation.core.components.eink.EinkSwitchRow
import tachiyomi.presentation.core.components.eink.einkVerticalScroll
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun MoreScreen(
    downloadQueueStateProvider: () -> DownloadQueueState,
    downloadedOnly: Boolean,
    onDownloadedOnlyChange: (Boolean) -> Unit,
    incognitoMode: Boolean,
    onIncognitoModeChange: (Boolean) -> Unit,
    einkMode: Boolean,
    onClickDownloadQueue: () -> Unit,
    onClickCategories: () -> Unit,
    onClickDataAndStorage: () -> Unit,
    onClickEinkMode: () -> Unit,
    onClickSettings: () -> Unit,
    onClickSupport: () -> Unit,
    onClickAbout: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(start = 32.dp, end = 32.dp, top = 24.dp),
    ) {
        EinkTitleRow(title = stringResource(MR.strings.label_more))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .einkVerticalScroll(rememberScrollState())
                .padding(top = 6.dp, bottom = 16.dp),
        ) {
            EinkSwitchRow(
                title = stringResource(MR.strings.label_downloaded_only),
                subtitle = stringResource(MR.strings.downloaded_only_summary),
                icon = MaterialSymbols.Rounded.CloudOff,
                checked = downloadedOnly,
                onCheckedChange = onDownloadedOnlyChange,
            )
            EinkSwitchRow(
                title = stringResource(MR.strings.pref_incognito_mode),
                subtitle = stringResource(MR.strings.pref_incognito_mode_summary),
                icon = MaterialSymbols.Rounded.Eyeglasses2,
                checked = incognitoMode,
                onCheckedChange = onIncognitoModeChange,
            )

            EinkGroupHeader(stringResource(MR.strings.more_group_content), Modifier.padding(top = 8.dp))
            EinkNavRow(
                title = stringResource(MR.strings.label_download_queue),
                value = downloadQueueSummary(downloadQueueStateProvider()),
                icon = MaterialSymbols.Rounded.Download,
                onClick = onClickDownloadQueue,
                minHeight = RowHeight,
            )
            EinkNavRow(
                title = stringResource(MR.strings.categories),
                icon = MaterialSymbols.AutoMirroredRounded.Label,
                onClick = onClickCategories,
                minHeight = RowHeight,
            )
            EinkNavRow(
                title = stringResource(MR.strings.label_data_storage),
                value = stringResource(MR.strings.more_data_summary),
                icon = MaterialSymbols.Rounded.Storage,
                onClick = onClickDataAndStorage,
                minHeight = RowHeight,
            )

            EinkGroupHeader(stringResource(MR.strings.more_group_app), Modifier.padding(top = 8.dp))
            EinkNavRow(
                title = stringResource(MR.strings.eink_mode),
                value = stringResource(if (einkMode) MR.strings.on else MR.strings.off),
                icon = MaterialSymbols.AutoMirroredRounded.ChromeReaderMode,
                onClick = onClickEinkMode,
                minHeight = RowHeight,
            )
            EinkNavRow(
                title = stringResource(MR.strings.label_settings),
                icon = MaterialSymbols.Rounded.Settings,
                onClick = onClickSettings,
                minHeight = RowHeight,
            )
            EinkNavRow(
                title = stringResource(MR.strings.pref_category_about),
                icon = MaterialSymbols.Rounded.Info,
                onClick = onClickAbout,
                minHeight = RowHeight,
            )
            EinkNavRow(
                title = stringResource(MR.strings.label_help),
                icon = MaterialSymbols.AutoMirroredRounded.Help,
                onClick = { uriHandler.openUri(Constants.URL_HELP) },
                minHeight = RowHeight,
            )
            EinkNavRow(
                title = stringResource(MR.strings.label_support_us),
                icon = MaterialSymbols.RoundedFilled.VolunteerActivism,
                onClick = onClickSupport,
                minHeight = RowHeight,
            )
        }
    }
}

@Composable
private fun downloadQueueSummary(state: DownloadQueueState): String? = when (state) {
    DownloadQueueState.Stopped -> null
    is DownloadQueueState.Paused -> if (state.pending == 0) {
        stringResource(MR.strings.paused)
    } else {
        pluralStringResource(MR.plurals.download_queue_summary, count = state.pending, state.pending) +
            " · " + stringResource(MR.strings.paused)
    }
    is DownloadQueueState.Downloading ->
        pluralStringResource(MR.plurals.download_queue_summary, count = state.pending, state.pending)
}

private val RowHeight = 50.dp
