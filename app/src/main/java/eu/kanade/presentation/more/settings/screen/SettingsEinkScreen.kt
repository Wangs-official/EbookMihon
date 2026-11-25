package eu.kanade.presentation.more.settings.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.icerock.moko.resources.StringResource
import eu.kanade.presentation.components.EinkTitleRow
import mihon.app.di.appGraph
import mihon.core.navigation.LocalNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ChromeReaderMode
import tachiyomi.core.common.preference.Preference
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.eink.EinkGroupHeader
import tachiyomi.presentation.core.components.eink.EinkStrokeWidth
import tachiyomi.presentation.core.components.eink.EinkSwitch
import tachiyomi.presentation.core.components.eink.EinkSwitchRow
import tachiyomi.presentation.core.components.eink.einkVerticalScroll
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState

private data class EinkOption(
    val preference: Preference<Boolean>,
    val title: StringResource,
    val summary: StringResource,
)

/**
 * The e-ink mode switch and the options it locks to their recommended values.
 */
@Composable
fun SettingsEinkScreen() {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val einkPreferences = remember { context.appGraph.einkPreferences }
    val einkMode by einkPreferences.einkMode.collectAsState()

    val groups = remember(einkPreferences) {
        with(einkPreferences) {
            listOf(
                MR.strings.eink_group_motion to listOf(
                    EinkOption(
                        disableUiAnimations,
                        MR.strings.eink_disable_ui_animations,
                        MR.strings.eink_disable_ui_animations_summary,
                    ),
                    EinkOption(
                        disablePageTransitions,
                        MR.strings.eink_disable_page_transitions,
                        MR.strings.eink_disable_page_transitions_summary,
                    ),
                ),
                MR.strings.eink_group_display to listOf(
                    EinkOption(pagedLists, MR.strings.eink_paged_lists, MR.strings.eink_paged_lists_summary),
                    EinkOption(highContrast, MR.strings.eink_high_contrast, MR.strings.eink_high_contrast_summary),
                    EinkOption(showCovers, MR.strings.eink_show_covers, MR.strings.eink_show_covers_summary),
                ),
                MR.strings.eink_group_refresh to listOf(
                    EinkOption(flashOnPageTurn, MR.strings.eink_flash, MR.strings.eink_flash_summary),
                    EinkOption(volumeKeyPaging, MR.strings.eink_volume_keys, MR.strings.eink_volume_keys_summary),
                ),
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(start = 32.dp, end = 32.dp, top = 20.dp),
    ) {
        EinkTitleRow(
            title = stringResource(MR.strings.eink_mode),
            navigateUp = navigator::pop,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .einkVerticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
        ) {
            MasterSwitchCard(
                checked = einkMode,
                onCheckedChange = { checked ->
                    if (!checked) {
                        // Leaving the mode starts from the values it was applying
                        groups.flatMap { it.second }.forEach { it.preference.set(true) }
                    }
                    einkPreferences.einkMode.set(checked)
                },
                modifier = Modifier.padding(top = 18.dp),
            )
            groups.forEach { (group, options) ->
                EinkGroupHeader(title = stringResource(group), modifier = Modifier.padding(top = 10.dp))
                options.forEach { option ->
                    val value by option.preference.collectAsState()
                    EinkSwitchRow(
                        title = stringResource(option.title),
                        subtitle = stringResource(option.summary),
                        checked = einkMode || value,
                        onCheckedChange = option.preference::set,
                        enabled = !einkMode,
                    )
                }
            }
        }
    }
}

@Composable
private fun MasterSwitchCard(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(EinkStrokeWidth, MaterialTheme.colorScheme.onSurface, shape)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                MaterialSymbols.AutoMirroredRounded.ChromeReaderMode,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = stringResource(MR.strings.eink_mode),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            EinkSwitch(checked = checked, onCheckedChange = null)
        }
        Text(
            text = stringResource(MR.strings.eink_mode_summary),
            fontSize = 13.sp,
            lineHeight = 21.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
