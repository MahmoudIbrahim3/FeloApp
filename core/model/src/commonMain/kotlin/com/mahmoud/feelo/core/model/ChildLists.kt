package com.mahmoud.feelo.core.model

import kotlinx.datetime.LocalDate
import kotlin.time.Instant

data class Favorite(
    val childId: String,
    val youtubeId: String,
    val addedAt: Instant,
)

/** A video a parent hid for one child. It never appears for that child again. */
data class HiddenVideo(
    val childId: String,
    val youtubeId: String,
    val hiddenAt: Instant,
)

/** Net videos a parent added to (or, when negative, took off) one child's total for one local day. */
data class ExtraGrant(
    val childId: String,
    val date: LocalDate,
    val videos: Int,
)
