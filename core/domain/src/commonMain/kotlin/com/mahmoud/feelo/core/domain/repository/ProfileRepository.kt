package com.mahmoud.feelo.core.domain.repository

import com.mahmoud.feelo.core.model.ChildProfile
import com.mahmoud.feelo.core.model.ChildSettings
import com.mahmoud.feelo.core.model.KnownCollection
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    fun observeProfiles(): Flow<List<ChildProfile>>

    fun observeProfile(id: String): Flow<ChildProfile?>

    suspend fun getProfile(id: String): ChildProfile?

    /** The profile and the collections its parent knows about, always from the same moment. */
    fun observeSettings(id: String): Flow<ChildSettings?>

    /** Creates a child. To change an existing one use [edit]: writing a whole profile back can undo another change. */
    suspend fun upsert(profile: ChildProfile, known: List<KnownCollection> = emptyList())

    /**
     * Reads one child, applies [change] and saves the result, all in one transaction: a catalog sync
     * and a parent's edit at the same moment both survive. [change] must be quick and pure.
     * Returns what was saved, or null for an unknown child.
     */
    suspend fun edit(id: String, change: (ChildSettings) -> ChildSettings): ChildSettings?

    suspend fun delete(id: String)
}
