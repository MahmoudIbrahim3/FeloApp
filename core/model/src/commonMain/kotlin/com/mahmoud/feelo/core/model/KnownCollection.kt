package com.mahmoud.feelo.core.model

import kotlin.time.Instant

/**
 * A collection that was already offered to one child's parent, or switched on automatically.
 * It is never offered or switched on by itself again, even if it is unpublished and comes back.
 * Whether the child may watch it is [ChildProfile.allowedCollectionIds], not this.
 */
data class KnownCollection(
    val collectionId: String,
    /** Switched on by the auto-add setting, not by the parent. */
    val autoAdded: Boolean = false,
    /** Until when it counts as newly added; null when it was never added as a new collection. */
    val newUntil: Instant? = null,
    /** The child has opened it: no more badge on Home. The parent's label stays until [newUntil]. */
    val opened: Boolean = false,
) {
    fun isRecentlyAdded(now: Instant): Boolean = newUntil != null && now < newUntil

    /** The "جديد" badge on child Home. */
    fun showsBadge(now: Instant): Boolean = !opened && isRecentlyAdded(now)
}

/** A child's profile and the collections their parent already knows about, read and saved together. */
data class ChildSettings(
    val profile: ChildProfile,
    /** By collection id. */
    val known: Map<String, KnownCollection> = emptyMap(),
)
