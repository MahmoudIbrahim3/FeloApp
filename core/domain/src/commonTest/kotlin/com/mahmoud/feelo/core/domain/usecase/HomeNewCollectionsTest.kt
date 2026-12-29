package com.mahmoud.feelo.core.domain.usecase

import com.mahmoud.feelo.core.domain.testing.CHILD
import com.mahmoud.feelo.core.domain.testing.Catalog
import com.mahmoud.feelo.core.domain.testing.FakeHiddenVideosRepository
import com.mahmoud.feelo.core.domain.testing.FakeProfileRepository
import com.mahmoud.feelo.core.domain.testing.FakeWatchHistoryRepository
import com.mahmoud.feelo.core.domain.testing.KUWAIT
import com.mahmoud.feelo.core.domain.testing.TestClock
import com.mahmoud.feelo.core.domain.testing.child
import com.mahmoud.feelo.core.domain.testing.kuwait
import com.mahmoud.feelo.core.model.KnownCollection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

/** Newly added collections on child Home: first and with a badge, but nothing moves while the child looks. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeNewCollectionsTest {

    private val start = kuwait(2026, 11, 4, 17, 0)
    private val profiles = FakeProfileRepository()
    private val entries = MutableStateFlow(0)
    private var latest: HomeFeed? = null

    private val feed: HomeFeed get() = assertNotNull(latest)
    private val order: List<String> get() = feed.collections.map { it.id }

    private fun added(id: String, until: Instant = start + 7.days) = KnownCollection(id, autoAdded = true, newUntil = until)

    private suspend fun TestScope.openHome(allowed: Set<String>, vararg known: KnownCollection) {
        profiles.upsert(child(allowed = allowed), known.toList())
        val getHomeFeed = GetHomeFeedUseCase(
            Catalog.repository(),
            profiles,
            FakeWatchHistoryRepository(),
            FakeHiddenVideosRepository(),
            TestClock(testScheduler, start),
            KUWAIT,
        )
        backgroundScope.launch { getHomeFeed(CHILD, entries).collect { latest = it } }
        runCurrent()
    }

    private fun TestScope.enterAgain() {
        entries.value++
        runCurrent()
    }

    /** What a sync does while Home is open. */
    private suspend fun TestScope.autoAdd(id: String) {
        profiles.edit(CHILD) {
            it.copy(
                profile = it.profile.copy(allowedCollectionIds = it.profile.allowedCollectionIds + id),
                known = it.known + (id to added(id)),
            )
        }
        runCurrent()
    }

    @Test
    fun newCollectionsComeFirstWithABadge() = runTest {
        openHome(setOf("letters", "numbers", "stories"), KnownCollection("letters"), KnownCollection("numbers"), added("stories"))

        assertEquals(listOf("stories", "letters", "numbers"), order)
        assertEquals(setOf("stories"), feed.newCollectionIds)
        val shelves = feed.shelves.map { it.collection.id }
        assertEquals(order.filter { it in shelves }, shelves, "the sections follow the covers")
    }

    @Test
    fun withoutNewCollectionsTheOrderIsTheCatalogs() = runTest {
        openHome(setOf("letters", "numbers", "stories"), KnownCollection("stories"))
        assertEquals(listOf("letters", "numbers", "stories"), order)
        assertEquals(emptySet(), feed.newCollectionIds)
    }

    @Test
    fun aCollectionAddedWhileTheChildIsLookingWaitsForTheNextEntry() = runTest {
        openHome(setOf("letters", "numbers"), KnownCollection("letters"), KnownCollection("numbers"))
        val before = feed

        autoAdd("stories")
        assertEquals(before.collections, feed.collections)
        assertEquals(before.newToday, feed.newToday)
        assertEquals(before.shelves, feed.shelves)

        enterAgain()
        assertEquals(listOf("stories", "letters", "numbers"), order)
        assertEquals(setOf("stories"), feed.newCollectionIds)
    }

    @Test
    fun anEmptyHomeShowsThemAtOnce() = runTest {
        openHome(emptySet())
        assertEquals(emptyList(), order)

        autoAdd("stories")
        assertEquals(listOf("stories"), order)
    }

    @Test
    fun oneTheParentSwitchedOnThemselvesShowsAtOnceAndMovesNothing() = runTest {
        openHome(setOf("numbers", "stories"))
        profiles.edit(CHILD) { it.copy(profile = it.profile.copy(allowedCollectionIds = setOf("letters", "numbers", "stories"))) }
        runCurrent()
        assertEquals(listOf("numbers", "stories", "letters"), order)

        enterAgain()
        assertEquals(listOf("letters", "numbers", "stories"), order)
    }

    @Test
    fun oneTheParentSwitchedOffLeavesAtOnce() = runTest {
        openHome(setOf("letters", "numbers", "stories"))
        profiles.edit(CHILD) { it.copy(profile = it.profile.copy(allowedCollectionIds = setOf("letters", "stories"))) }
        runCurrent()
        assertEquals(listOf("letters", "stories"), order)
    }

    @Test
    fun openingItEndsTheBadge_andItMovesBackOnTheNextEntry() = runTest {
        openHome(setOf("letters", "stories"), added("stories"))
        MarkCollectionOpenedUseCase(profiles)(CHILD, "stories")
        runCurrent()
        assertEquals(emptySet(), feed.newCollectionIds)
        assertEquals(listOf("stories", "letters"), order)

        enterAgain()
        assertEquals(listOf("letters", "stories"), order)
    }

    @Test
    fun theBadgeExpires() = runTest {
        openHome(setOf("letters", "stories"), added("stories", until = start + 1.hours))
        assertEquals(setOf("stories"), feed.newCollectionIds)

        advanceTimeBy(1.hours)
        enterAgain()
        assertEquals(emptySet(), feed.newCollectionIds)
        assertEquals(listOf("letters", "stories"), order)
    }
}
