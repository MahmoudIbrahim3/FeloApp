package com.mahmoud.feelo.core.domain.usecase

import com.mahmoud.feelo.core.domain.repository.FavoritesRepository
import com.mahmoud.feelo.core.domain.repository.HiddenVideosRepository
import com.mahmoud.feelo.core.domain.repository.WatchHistoryRepository
import com.mahmoud.feelo.core.domain.time.today
import com.mahmoud.feelo.core.model.Favorite
import com.mahmoud.feelo.core.model.HiddenVideo
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.TimeZone
import kotlin.time.Clock

/** Parent (behind the gate) grants extra videos for today only, e.g. +1 or +3. */
class GrantExtraVideosUseCase(
    private val history: WatchHistoryRepository,
    private val clock: Clock,
    private val timeZone: TimeZone,
) {
    suspend operator fun invoke(childId: String, videos: Int) {
        require(videos > 0) { "videos must be > 0" }
        history.addExtraVideos(childId, clock.today(timeZone), videos)
    }
}

/**
 * Parent (behind the gate) takes one video off today's total (-1), or [MINUTES_PER_EXTRA_VIDEO]
 * minutes in minutes mode. It undoes an extra, or goes below the daily limit, for today only.
 * It does nothing when [canRemoveVideo] is false.
 */
class RemoveVideoTodayUseCase(
    private val getQuota: GetDailyQuotaUseCase,
    private val history: WatchHistoryRepository,
    private val clock: Clock,
    private val timeZone: TimeZone,
) {
    // Fast taps run one after the other, so each one checks the total the previous one left.
    private val mutex = Mutex()

    suspend operator fun invoke(childId: String) = mutex.withLock {
        if (getQuota.current(childId)?.canRemoveVideo == true) {
            history.addExtraVideos(childId, clock.today(timeZone), -1)
        }
    }

    /**
     * Drops today's reduction, if any (extras stay). Called when the parent picks another daily
     * limit: a reduction made for the old limit could leave nothing of a smaller one.
     */
    suspend fun reset(childId: String) = mutex.withLock {
        val date = clock.today(timeZone)
        val extras = history.getExtraVideos(childId, date)
        if (extras < 0) history.addExtraVideos(childId, date, -extras)
    }
}

/**
 * Parent hides a video for one child. It is saved locally first (and removed from that child's
 * favorites), then reported to the backend as `{youtubeId, reason}` only. Reporting is
 * best-effort: a failure never undoes the hide.
 */
class HideVideoUseCase(
    private val hidden: HiddenVideosRepository,
    private val favorites: FavoritesRepository,
    private val report: ReportVideoUseCase,
    private val clock: Clock,
) {
    suspend operator fun invoke(childId: String, youtubeId: String) {
        hidden.hide(HiddenVideo(childId, youtubeId, clock.now()))
        favorites.remove(childId, youtubeId)
        // Best-effort: the hide already applies on this device even if the report fails.
        report(youtubeId, VideoReportReason.ParentHidden)
    }
}

/** Adds or removes a favorite. Returns the new state (true = now a favorite). */
class ToggleFavoriteUseCase(
    private val favorites: FavoritesRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(childId: String, youtubeId: String): Boolean =
        if (favorites.isFavorite(childId, youtubeId)) {
            favorites.remove(childId, youtubeId)
            false
        } else {
            favorites.add(Favorite(childId, youtubeId, clock.now()))
            true
        }
}
