package com.mahmoud.feelo.core.designsystem.icon

import androidx.compose.runtime.Immutable
import com.mahmoud.feelo.core.designsystem.resources.Res
import com.mahmoud.feelo.core.designsystem.resources.ic_book
import com.mahmoud.feelo.core.designsystem.resources.ic_chart_column
import com.mahmoud.feelo.core.designsystem.resources.ic_check
import com.mahmoud.feelo.core.designsystem.resources.ic_chevron_left
import com.mahmoud.feelo.core.designsystem.resources.ic_chevron_right
import com.mahmoud.feelo.core.designsystem.resources.ic_delete
import com.mahmoud.feelo.core.designsystem.resources.ic_eye_off
import com.mahmoud.feelo.core.designsystem.resources.ic_heart
import com.mahmoud.feelo.core.designsystem.resources.ic_heart_filled
import com.mahmoud.feelo.core.designsystem.resources.ic_house
import com.mahmoud.feelo.core.designsystem.resources.ic_house_filled
import com.mahmoud.feelo.core.designsystem.resources.ic_image
import com.mahmoud.feelo.core.designsystem.resources.ic_info
import com.mahmoud.feelo.core.designsystem.resources.ic_leaf
import com.mahmoud.feelo.core.designsystem.resources.ic_list_filter
import com.mahmoud.feelo.core.designsystem.resources.ic_lock
import com.mahmoud.feelo.core.designsystem.resources.ic_moon
import com.mahmoud.feelo.core.designsystem.resources.ic_play
import com.mahmoud.feelo.core.designsystem.resources.ic_play_filled
import com.mahmoud.feelo.core.designsystem.resources.ic_plus
import com.mahmoud.feelo.core.designsystem.resources.ic_rotate_ccw
import com.mahmoud.feelo.core.designsystem.resources.ic_star
import com.mahmoud.feelo.core.designsystem.resources.ic_star_filled
import com.mahmoud.feelo.core.designsystem.resources.ic_timer
import com.mahmoud.feelo.core.designsystem.resources.ic_x
import org.jetbrains.compose.resources.DrawableResource

/**
 * A bundled vector icon. [autoMirror] icons are drawn for LTR and flipped in RTL
 * (direction-dependent glyphs like back / forward chevrons).
 */
@Immutable
data class FeeloIcon(val resource: DrawableResource, val autoMirror: Boolean = false)

/** Icons from the Lucide set (ISC license, see core/designsystem/licenses). */
object FeeloIcons {
    /** Points to the start edge: right in RTL. */
    val Back = FeeloIcon(Res.drawable.ic_chevron_left, autoMirror = true)
    /** Points to the end edge: left in RTL ("see all"). */
    val Forward = FeeloIcon(Res.drawable.ic_chevron_right, autoMirror = true)
    val Close = FeeloIcon(Res.drawable.ic_x)
    val Lock = FeeloIcon(Res.drawable.ic_lock)
    val Home = FeeloIcon(Res.drawable.ic_house)
    val HomeFilled = FeeloIcon(Res.drawable.ic_house_filled)
    val Heart = FeeloIcon(Res.drawable.ic_heart)
    val HeartFilled = FeeloIcon(Res.drawable.ic_heart_filled)
    /** Media icons are not mirrored in RTL. */
    val Play = FeeloIcon(Res.drawable.ic_play)
    val PlayFilled = FeeloIcon(Res.drawable.ic_play_filled)
    val Replay = FeeloIcon(Res.drawable.ic_rotate_ccw)
    val Plus = FeeloIcon(Res.drawable.ic_plus)
    val Check = FeeloIcon(Res.drawable.ic_check)
    /** PIN pad backspace; the pad is always LTR so this never mirrors. */
    val Backspace = FeeloIcon(Res.drawable.ic_delete)
    val Star = FeeloIcon(Res.drawable.ic_star)
    val StarFilled = FeeloIcon(Res.drawable.ic_star_filled)
    val Timer = FeeloIcon(Res.drawable.ic_timer)
    val Chart = FeeloIcon(Res.drawable.ic_chart_column)
    val Info = FeeloIcon(Res.drawable.ic_info)
    val Image = FeeloIcon(Res.drawable.ic_image)
    val Book = FeeloIcon(Res.drawable.ic_book)
    val Leaf = FeeloIcon(Res.drawable.ic_leaf)
    val Moon = FeeloIcon(Res.drawable.ic_moon)
    /** "اخفيه" on the Activity screen. */
    val EyeOff = FeeloIcon(Res.drawable.ic_eye_off)
    /** Onboarding: "no endless suggestions". */
    val ListFilter = FeeloIcon(Res.drawable.ic_list_filter)

    /** Icons usable as a collection cover mark, keyed by `CoverMark.Icon.key`. */
    private val coverIcons: Map<String, FeeloIcon> = mapOf(
        "book" to Book,
        "heart" to Heart,
        "leaf" to Leaf,
        "moon" to Moon,
        "star" to Star,
        "play" to Play,
        "home" to Home,
        "timer" to Timer,
    )

    /** Unknown keys fall back to [Star] so a new backend key never crashes the app. */
    fun forCoverKey(key: String): FeeloIcon = coverIcons[key.lowercase()] ?: Star
}
