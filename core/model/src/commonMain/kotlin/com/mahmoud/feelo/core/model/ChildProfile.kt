package com.mahmoud.feelo.core.model

/** A child on this device. v1 has no accounts: profiles never leave the device. */
data class ChildProfile(
    val id: String,
    val nickname: String,
    /** ARGB, e.g. `0xFFFFB627`. */
    val avatarColor: Long,
    val ageBand: AgeBand,
    val allowedCollectionIds: Set<String>,
    val dailyLimit: DailyLimit,
    /** New collections for this child's age are switched on by themselves after a catalog sync. */
    val autoAddNewCollections: Boolean = false,
    /**
     * Children from before collections were tracked (database v5): we can't tell which switched-off
     * collections the parent rejected and which they never saw, so the first "new collections" card
     * uses neutral wording. False once that card was answered.
     */
    val neutralNewCard: Boolean = false,
)

/** What the parent limits per day: a number of videos or a number of minutes. */
sealed interface DailyLimit {
    data class Videos(val count: Int) : DailyLimit {
        init { require(count >= 0) { "count must be >= 0" } }
    }

    data class Minutes(val minutes: Int) : DailyLimit {
        init { require(minutes >= 0) { "minutes must be >= 0" } }
    }
}
