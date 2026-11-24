package eu.kanade.domain.ui

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import eu.kanade.tachiyomi.util.system.DeviceUtil
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.PreferenceStore

/**
 * While [einkMode] is on, every option is locked to its recommended value, so read the `is…` members
 * rather than the option preferences.
 */
@Inject
@SingleIn(AppScope::class)
class EinkPreferences(
    preferenceStore: PreferenceStore,
) {

    val einkMode: Preference<Boolean> = preferenceStore.getBoolean("eink_mode", DeviceUtil.isEinkDevice)

    val disableUiAnimations: Preference<Boolean> = preferenceStore.getBoolean("eink_disable_ui_animations", true)

    val highContrast: Preference<Boolean> = preferenceStore.getBoolean("eink_high_contrast", true)

    fun isUiAnimationsDisabled(): Boolean = einkMode.get() || disableUiAnimations.get()

    fun isHighContrast(): Boolean = einkMode.get() || highContrast.get()
}
