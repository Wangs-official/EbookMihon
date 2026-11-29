package eu.kanade.domain.ui

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import eu.kanade.tachiyomi.util.system.DeviceUtil
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.PreferenceStore

/**
 * While [einkMode] is on, every option is locked to its recommended value, so read the `is…` and `…Changes`
 * members rather than the option preferences.
 */
@Inject
@SingleIn(AppScope::class)
class EinkPreferences(
    preferenceStore: PreferenceStore,
) {

    val einkMode: Preference<Boolean> = preferenceStore.getBoolean("eink_mode", DeviceUtil.isEinkDevice)

    val disableUiAnimations: Preference<Boolean> = preferenceStore.getBoolean("eink_disable_ui_animations", true)

    val disablePageTransitions: Preference<Boolean> = preferenceStore.getBoolean(
        "eink_disable_page_transitions",
        true,
    )

    val pagedLists: Preference<Boolean> = preferenceStore.getBoolean("eink_paged_lists", true)

    val highContrast: Preference<Boolean> = preferenceStore.getBoolean("eink_high_contrast", true)

    val showCovers: Preference<Boolean> = preferenceStore.getBoolean("eink_show_covers", true)

    val flashOnPageTurn: Preference<Boolean> = preferenceStore.getBoolean("eink_flash_on_page_turn", true)

    val volumeKeyPaging: Preference<Boolean> = preferenceStore.getBoolean("eink_volume_key_paging", true)

    fun isUiAnimationsDisabled(): Boolean = locked(disableUiAnimations)

    fun uiAnimationsDisabledChanges(): Flow<Boolean> = lockedChanges(disableUiAnimations)

    fun isHighContrast(): Boolean = locked(highContrast)

    fun highContrastChanges(): Flow<Boolean> = lockedChanges(highContrast)

    fun isVolumeKeyPaging(): Boolean = locked(volumeKeyPaging)

    fun volumeKeyPagingChanges(): Flow<Boolean> = lockedChanges(volumeKeyPaging)

    fun isPageTransitionsDisabled(): Boolean = locked(disablePageTransitions)

    fun pageTransitionsDisabledChanges(): Flow<Boolean> = lockedChanges(disablePageTransitions)

    fun isFlashOnPageTurn(): Boolean = locked(flashOnPageTurn)

    fun flashOnPageTurnChanges(): Flow<Boolean> = lockedChanges(flashOnPageTurn)

    fun isPagedLists(): Boolean = locked(pagedLists)

    fun pagedListsChanges(): Flow<Boolean> = lockedChanges(pagedLists)

    fun isShowCovers(): Boolean = locked(showCovers)

    fun showCoversChanges(): Flow<Boolean> = lockedChanges(showCovers)

    private fun locked(option: Preference<Boolean>): Boolean = einkMode.get() || option.get()

    private fun lockedChanges(option: Preference<Boolean>): Flow<Boolean> =
        combine(einkMode.changes(), option.changes()) { eink, value -> eink || value }

    companion object {
        /** Pages between the full refreshes that clear e-ink ghosting. */
        const val FLASH_PAGE_INTERVAL = 5
    }
}
