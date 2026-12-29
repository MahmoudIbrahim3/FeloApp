package com.mahmoud.feelo.core.data.repository

import app.cash.turbine.test
import com.mahmoud.feelo.core.data.catalog.FakeCatalogDataSource
import com.mahmoud.feelo.core.data.db.FeeloDatabase
import com.mahmoud.feelo.core.data.db.inMemoryFeeloDatabase
import com.mahmoud.feelo.core.data.prefs.InMemoryPreferencesDataStore
import com.mahmoud.feelo.core.domain.usecase.GetDailyQuotaUseCase
import com.mahmoud.feelo.core.domain.usecase.GetUpNextUseCase
import com.mahmoud.feelo.core.domain.usecase.HideVideoUseCase
import com.mahmoud.feelo.core.domain.usecase.ReportVideoUseCase
import com.mahmoud.feelo.core.domain.usecase.StartWatchResult
import com.mahmoud.feelo.core.domain.usecase.StartWatchUseCase
import com.mahmoud.feelo.core.domain.usecase.UpNextResult
import com.mahmoud.feelo.core.model.AgeBand
import com.mahmoud.feelo.core.model.ChildProfile
import com.mahmoud.feelo.core.model.DailyLimit
import com.mahmoud.feelo.core.model.Favorite
import com.mahmoud.feelo.core.model.HiddenVideo
import com.mahmoud.feelo.core.model.KnownCollection
import com.mahmoud.feelo.core.model.WatchEvent
import com.mahmoud.feelo.core.model.WatchSource
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

/** Room repositories against a real in-memory database (bundled SQLite). Runs on the iOS simulator. */
class RoomRepositoriesTest {

    private val db: FeeloDatabase = inMemoryFeeloDatabase()
    private val profiles = RoomProfileRepository(db)
    private val history = RoomWatchHistoryRepository(db.watchHistoryDao())
    private val favorites = RoomFavoritesRepository(db.favoritesDao())
    private val hidden = RoomHiddenVideosRepository(db.hiddenVideosDao())
    private val prefs = InMemoryPreferencesDataStore()
    private val now = Instant.parse("2026-11-04T14:00:00Z")
    private val fixedClock = object : Clock {
        override fun now(): Instant = now
    }
    private val catalog = OfflineFirstCatalogRepository(db.catalogDao(), FakeCatalogDataSource(), prefs, fixedClock)
    private val child = ChildProfile("c1", "عُمر", 0xFFFFB627, AgeBand.A6_8, setOf("letters", "numbers"), DailyLimit.Videos(3))

    @AfterTest
    fun tearDown() = db.close()

    private fun event(id: String, youtubeId: String, at: Instant, childId: String = "c1") =
        WatchEvent(id, childId, youtubeId, at, watchedSec = 0, completed = false, countsTowardLimit = true)

    @Test
    fun profilesUpsertObserveAndDeleteWithTheirData() = runTest {
        profiles.upsert(child)
        profiles.upsert(child.copy(id = "c2", nickname = "مريم"))
        profiles.upsert(child.copy(dailyLimit = DailyLimit.Minutes(30)))
        history.record(event("e1", "REPLACE_L01", now))
        favorites.add(Favorite("c1", "REPLACE_L01", now))
        hidden.hide(HiddenVideo("c1", "REPLACE_L02", now))
        history.addExtraVideos("c1", LocalDate(2026, 11, 4), 1)

        assertEquals(listOf("c1", "c2"), profiles.observeProfiles().first().map { it.id })
        assertEquals(DailyLimit.Minutes(30), profiles.getProfile("c1")?.dailyLimit)

        profiles.delete("c1")

        assertNull(profiles.getProfile("c1"))
        assertEquals(emptyList(), history.getEvents("c1", Instant.DISTANT_PAST, Instant.DISTANT_FUTURE))
        assertFalse(favorites.isFavorite("c1", "REPLACE_L01"))
        assertEquals(emptySet(), hidden.getHiddenIds("c1"))
        assertEquals(0, history.getExtraVideos("c1", LocalDate(2026, 11, 4)))
        assertEquals(listOf("c2"), profiles.observeProfiles().first().map { it.id })
    }

    @Test
    fun knownCollectionsAreSavedWithTheChildAndDeletedWithIt() = runTest {
        profiles.upsert(child, known = listOf(KnownCollection("letters"), KnownCollection("numbers")))
        profiles.upsert(child.copy(id = "c2"), known = listOf(KnownCollection("letters")))
        assertEquals(setOf("letters", "numbers"), profiles.observeSettings("c1").first()?.known?.keys)

        profiles.delete("c1")
        assertNull(profiles.observeSettings("c1").first())

        // The same id again starts empty: nothing was left behind. The other child keeps its own.
        profiles.upsert(child)
        assertEquals(emptyMap(), profiles.observeSettings("c1").first()?.known)
        assertEquals(setOf("letters"), profiles.observeSettings("c2").first()?.known?.keys)
    }

    @Test
    fun editSavesTheProfileAndTheKnownCollectionsTogether() = runTest {
        profiles.upsert(child, known = listOf(KnownCollection("letters")))
        val added = KnownCollection("stories", autoAdded = true, newUntil = now + 1.hours)

        profiles.edit("c1") {
            it.copy(
                profile = it.profile.copy(allowedCollectionIds = it.profile.allowedCollectionIds + "stories"),
                known = it.known + ("stories" to added),
            )
        }

        val saved = profiles.observeSettings("c1").first()
        assertEquals(setOf("letters", "numbers", "stories"), saved?.profile?.allowedCollectionIds)
        assertEquals(added, saved?.known?.get("stories"))
        assertNull(profiles.edit("nobody") { it })
    }

    @Test
    fun aFailedEditSavesNothing() = runTest {
        profiles.upsert(child)
        assertFailsWith<IllegalStateException> { profiles.edit("c1") { error("stop") } }
        assertEquals(child, profiles.getProfile("c1"))
    }

    @Test
    fun aLimitChangeDuringAnAutoAddLosesNeitherEdit() = runTest {
        profiles.upsert(child)
        coroutineScope {
            repeat(20) { i ->
                launch(Dispatchers.Default) {
                    profiles.edit("c1") {
                        it.copy(profile = it.profile.copy(allowedCollectionIds = it.profile.allowedCollectionIds + "new$i"))
                    }
                }
                launch(Dispatchers.Default) {
                    profiles.edit("c1") { it.copy(profile = it.profile.copy(dailyLimit = DailyLimit.Videos(10))) }
                }
            }
        }

        val saved = profiles.getProfile("c1")
        assertEquals(DailyLimit.Videos(10), saved?.dailyLimit)
        assertEquals(child.allowedCollectionIds + (0 until 20).map { "new$it" }, saved?.allowedCollectionIds)
    }

    @Test
    fun eventsAreQueriedByHalfOpenRangeOldestFirst() = runTest {
        history.record(event("b", "V2", now + 1.hours))
        history.record(event("a", "V1", now))
        history.record(event("c", "V3", now + 2.hours))
        history.record(event("other", "V1", now, childId = "c2"))

        val events = history.getEvents("c1", now, now + 2.hours)

        assertEquals(listOf("a", "b"), events.map { it.id })
    }

    @Test
    fun progressUpdatesAreObserved() = runTest {
        history.record(event("e1", "V1", now))
        history.observeEvents("c1", now, now + 1.hours).test {
            assertEquals(0, awaitItem().single().watchedSec)
            history.updateProgress("e1", watchedSec = 90, positionSec = 75, completed = true)
            val updated = awaitItem().single()
            assertEquals(90, updated.watchedSec)
            assertEquals(75, updated.positionSec)
            assertTrue(updated.completed)
        }
    }

    @Test
    fun extrasAddUpPerChildAndDay() = runTest {
        val today = LocalDate(2026, 11, 4)
        history.addExtraVideos("c1", today, 1)
        history.addExtraVideos("c1", today, 3)
        history.addExtraVideos("c1", LocalDate(2026, 11, 5), 1)

        assertEquals(4, history.getExtraVideos("c1", today))
        assertEquals(4, history.observeExtraVideos("c1", today).first())
        assertEquals(0, history.getExtraVideos("c2", today))
    }

    @Test
    fun favoritesNewestFirstAndRemovable() = runTest {
        favorites.add(Favorite("c1", "V1", now))
        favorites.add(Favorite("c1", "V2", now + 1.minutes))

        assertEquals(listOf("V2", "V1"), favorites.observeFavorites("c1").first().map { it.youtubeId })
        assertTrue(favorites.isFavorite("c1", "V1"))

        favorites.remove("c1", "V1")
        assertFalse(favorites.isFavorite("c1", "V1"))
    }

    @Test
    fun hidingTwiceKeepsOneRow() = runTest {
        hidden.hide(HiddenVideo("c1", "V1", now))
        hidden.hide(HiddenVideo("c1", "V1", now + 1.hours))

        assertEquals(setOf("V1"), hidden.observeHiddenIds("c1").first())
    }

    @Test
    fun catalogRefreshReplacesTheCacheAndRecordsTheTime() = runTest {
        assertNull(catalog.lastRefreshedAt())
        assertEquals(emptyList(), catalog.observeVideos().first())

        catalog.refresh(now)
        catalog.refresh(now + 1.hours)

        assertEquals(FakeCatalogDataSource.COLLECTIONS, catalog.observeCollections().first())
        assertEquals(FakeCatalogDataSource.VIDEOS.size, catalog.observeVideos().first().size)
        assertEquals(FakeCatalogDataSource.VIDEOS.toSet(), catalog.observeVideos().first().toSet())
        assertEquals(now + 1.hours, catalog.lastRefreshedAt())
    }

    @Test
    fun useCasesWorkEndToEndOnRoom() = runTest {
        val clock = object : Clock {
            override fun now(): Instant = now
        }
        val tz = TimeZone.of("Asia/Kuwait")
        catalog.refresh(now)
        profiles.upsert(child.copy(dailyLimit = DailyLimit.Videos(2)))
        var id = 0
        val start = StartWatchUseCase(profiles, history, { "e${id++}" }, clock, tz)
        val quota = GetDailyQuotaUseCase(profiles, history, clock, tz)
        val upNext = GetUpNextUseCase(catalog, profiles, history, hidden, quota, clock, tz)

        assertIs<StartWatchResult.Allowed>(start("c1", "REPLACE_L01", WatchSource.Home))
        HideVideoUseCase(hidden, favorites, ReportVideoUseCase(NoOpVideoReporter), clock)("c1", "REPLACE_L02")

        val choices = assertIs<UpNextResult.Choices>(upNext("c1", "REPLACE_L01"))
        assertEquals("REPLACE_L03", choices.primary?.youtubeId)
        assertTrue(choices.all.size <= 3)

        assertEquals(false, assertIs<StartWatchResult.Allowed>(start("c1", "REPLACE_L01", WatchSource.UpNextReplay)).countsTowardLimit)
        assertIs<StartWatchResult.Allowed>(start("c1", "REPLACE_L03", WatchSource.UpNext))
        assertEquals(StartWatchResult.LimitReached, start("c1", "REPLACE_L04", WatchSource.UpNext))
        assertEquals(UpNextResult.LimitReached, upNext("c1", "REPLACE_L03"))
        assertEquals(2, quota.current("c1")?.used)
    }
}
