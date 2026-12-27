package com.mahmoud.feelo.core.domain.repository

import com.mahmoud.feelo.core.model.WatchEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

/** Watch events and the parent's per-day extra-video grants. Everything stays on the device. */
interface WatchHistoryRepository {
    /** Events of [childId] with `from <= startedAt < until`, oldest first. */
    fun observeEvents(childId: String, from: Instant, until: Instant): Flow<List<WatchEvent>>

    suspend fun getEvents(childId: String, from: Instant, until: Instant): List<WatchEvent>

    suspend fun record(event: WatchEvent)

    /** [watchedSec] = seconds actually played, [positionSec] = last playback position. */
    suspend fun updateProgress(eventId: String, watchedSec: Int, positionSec: Int, completed: Boolean)

    /** Net videos a parent added (or removed: negative) for [childId] on [date]; 0 when none. */
    fun observeExtraVideos(childId: String, date: LocalDate): Flow<Int>

    suspend fun getExtraVideos(childId: String, date: LocalDate): Int

    /** Adds [videos] (negative to remove, never 0) to the extras already saved for [date]. */
    suspend fun addExtraVideos(childId: String, date: LocalDate, videos: Int)
}
