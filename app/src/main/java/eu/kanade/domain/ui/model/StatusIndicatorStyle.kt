package eu.kanade.domain.ui.model

import dev.icerock.moko.resources.StringResource
import tachiyomi.i18n.MR

enum class StatusIndicatorStyle(val titleRes: StringResource) {
    SINGLE_ROW(MR.strings.pref_status_style_single),
    TWO_ROWS(MR.strings.pref_status_style_two_rows),

    /** Time over the Wi-Fi glyph inside a ring filled with the battery level. */
    RING(MR.strings.pref_status_style_ring),
}
