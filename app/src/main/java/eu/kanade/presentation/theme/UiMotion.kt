package eu.kanade.presentation.theme

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.material3.MotionScheme
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.ViewConfiguration
import eu.kanade.domain.ui.EinkPreferences

/**
 * Finishes every Compose animation on its first frame while UI animations are off, including those in
 * libraries and Material components the app doesn't control. Read on each animation, so the option applies
 * without recreating the screen.
 */
class UiMotionDurationScale(private val einkPreferences: EinkPreferences) : MotionDurationScale {
    override val scaleFactor: Float
        get() = if (einkPreferences.isUiAnimationsDisabled()) 0f else 1f
}

/**
 * Material motion that jumps straight to the end state.
 */
internal object SnapMotionScheme : MotionScheme {
    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = snap()
}

/**
 * Caps fling velocity at 1px/s, so a list stops where the finger lifts instead of gliding on. Scroll flings
 * ignore the animation duration scale, so this is the only way to stop them globally. Zero would crash the
 * velocity tracker, and flings at or below 1px/s are skipped.
 */
internal class NoFlingViewConfiguration(private val base: ViewConfiguration) : ViewConfiguration by base {
    override val maximumFlingVelocity: Float get() = 1f
}
