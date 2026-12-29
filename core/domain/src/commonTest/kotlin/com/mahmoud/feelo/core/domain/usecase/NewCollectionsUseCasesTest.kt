package com.mahmoud.feelo.core.domain.usecase

import com.mahmoud.feelo.core.domain.testing.CHILD
import com.mahmoud.feelo.core.domain.testing.Catalog
import com.mahmoud.feelo.core.domain.testing.FakeHiddenVideosRepository
import com.mahmoud.feelo.core.domain.testing.FakeProfileRepository
import com.mahmoud.feelo.core.domain.testing.FixedClock
import com.mahmoud.feelo.core.domain.testing.OTHER_CHILD
import com.mahmoud.feelo.core.domain.testing.child
import com.mahmoud.feelo.core.domain.testing.collection
import com.mahmoud.feelo.core.domain.testing.kuwait
import com.mahmoud.feelo.core.domain.testing.video
import com.mahmoud.feelo.core.model.AgeBand
import com.mahmoud.feelo.core.model.ChildSettings
import com.mahmoud.feelo.core.model.DailyLimit
import com.mahmoud.feelo.core.model.HiddenVideo
import com.mahmoud.feelo.core.model.KnownCollection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

/**
 * The shared catalog, for a 6-8 child with only "letters" switched on and known: "numbers" and
 * "stories" are new, "science" is for 9-12.
 */
class NewCollectionsUseCasesTest {

    private val now = kuwait(2026, 11, 4, 17, 0)
    private val clock = FixedClock(now)
    private val catalog = Catalog.repository()
    private val profiles = FakeProfileRepository()
    private val hidden = FakeHiddenVideosRepository()

    private val sync = SyncCatalogUseCase(catalog, clock, ApplyNewCollectionsUseCase(catalog, profiles, hidden, clock))
    private val observe = ObserveNewCollectionsUseCase(catalog, profiles, hidden, clock)
    private val answer = AnswerNewCollectionsUseCase(catalog, profiles, hidden, clock)
    private val setAutoAdd = SetAutoAddUseCase(catalog, profiles, hidden, clock)
    private val changeAge = ChangeAgeBandUseCase(catalog, profiles, hidden, clock)
    private val markOpened = MarkCollectionOpenedUseCase(profiles)
    private val update = UpdateChildSettingsUseCase(profiles, catalog)

    private suspend fun addChild(
        autoAdd: Boolean,
        id: String = CHILD,
        ageBand: AgeBand = AgeBand.A6_8,
        neutral: Boolean = false,
    ) = profiles.upsert(
        child(ageBand = ageBand, allowed = setOf("letters"), id = id)
            .copy(autoAddNewCollections = autoAdd, neutralNewCard = neutral),
        known = listOf(KnownCollection("letters")),
    )

    private fun settings(id: String = CHILD): ChildSettings = assertNotNull(profiles.settings(id))
    private fun allowed(id: String = CHILD): Set<String> = settings(id).profile.allowedCollectionIds
    private suspend fun waiting(id: String = CHILD): List<String> = observe(id).first().waiting.map { it.id }

    private suspend fun syncOk() = assertEquals(CatalogSync.Synced, sync())

    private fun unpublish(id: String) {
        catalog.collections.value = catalog.collections.value.filter { it.id != id }
        catalog.videos.value = catalog.videos.value.filter { it.collectionId != id }
    }

    private fun publishEverythingAgain() {
        catalog.collections.value = Catalog.collections
        catalog.videos.value = Catalog.videos
    }

    // After a sync

    @Test
    fun autoAddOn_switchesNewCollectionsOnForSevenDays() = runTest {
        addChild(autoAdd = true)
        syncOk()

        assertEquals(setOf("letters", "numbers", "stories"), allowed())
        assertEquals(KnownCollection("letters"), settings().known["letters"])
        for (id in listOf("numbers", "stories")) {
            assertEquals(KnownCollection(id, autoAdded = true, newUntil = now + 7.days), settings().known[id])
        }
        assertEquals(NewCollectionsStatus(autoAddedIds = setOf("numbers", "stories")), observe(CHILD).first())
    }

    @Test
    fun autoAddOff_switchesNothingOn_andTheyWaitForTheParent() = runTest {
        addChild(autoAdd = false)
        val before = settings()
        syncOk()

        assertEquals(before, settings())
        assertEquals(listOf("numbers", "stories"), waiting())
    }

    @Test
    fun syncingTwiceGivesTheSameResult() = runTest {
        addChild(autoAdd = true)
        syncOk()
        val first = settings()

        clock.instant = now + 1.days
        syncOk()
        assertEquals(first, settings(), "a later sync does not restart the 7 days")
    }

    @Test
    fun aFailedSyncChangesNothing() = runTest {
        addChild(autoAdd = true, neutral = true)
        val before = settings()
        catalog.refreshError = IllegalStateException("offline")

        assertIs<CatalogSync.Failed>(sync())
        assertEquals(before, settings())
    }

    @Test
    fun whatTheParentSwitchedOffStaysOff_alsoAfterUnpublishAndRepublish() = runTest {
        addChild(autoAdd = true)
        syncOk()
        update.setCollectionAllowed(CHILD, "numbers", allowed = false)

        syncOk()
        assertEquals(setOf("letters", "stories"), allowed())

        unpublish("numbers")
        syncOk()
        publishEverythingAgain()
        syncOk()

        assertEquals(setOf("letters", "stories"), allowed())
        assertEquals(emptyList(), waiting())
        // Nor does turning auto-add off and on again bring it back.
        setAutoAdd(CHILD, on = false)
        setAutoAdd(CHILD, on = true)
        assertEquals(setOf("letters", "stories"), allowed())
    }

    @Test
    fun aRepublishedCollectionTheParentDeclinedIsNotOfferedAgain() = runTest {
        addChild(autoAdd = false)
        answer.notNow(CHILD, listOf("numbers", "stories"))

        unpublish("stories")
        syncOk()
        publishEverythingAgain()
        syncOk()

        assertEquals(emptyList(), waiting())
        assertEquals(setOf("letters"), allowed())
    }

    @Test
    fun wrongAgeBandOrNothingToWatchIsNotNew() = runTest {
        catalog.collections.value = listOf(
            collection("letters", 1),
            collection("older", 2, ageBands = setOf(AgeBand.A9_12)),
            collection("empty", 3),
            collection("olderVideos", 4),
            collection("unplayable", 5),
            collection("allHidden", 6),
        )
        catalog.videos.value = listOf(
            video("L1", "letters", 1),
            video("O1", "older", 1),
            video("V1", "olderVideos", 1, ageBands = setOf(AgeBand.A9_12)),
            video("U1", "unplayable", 1, embeddable = false),
            video("H1", "allHidden", 1),
        )
        hidden.hide(HiddenVideo(CHILD, "H1", now))
        addChild(autoAdd = true)
        syncOk()

        assertEquals(setOf("letters"), allowed())
        assertEquals(setOf("letters"), settings().known.keys, "not known either: it can still become new")

        // Its first video arrives later: now it is new.
        catalog.videos.value += video("E1", "empty", 1)
        syncOk()
        assertEquals(setOf("letters", "empty"), allowed())
    }

    @Test
    fun eachChildFollowsItsOwnSetting() = runTest {
        addChild(autoAdd = true)
        addChild(autoAdd = false, id = OTHER_CHILD, ageBand = AgeBand.A9_12)
        syncOk()

        assertEquals(setOf("letters", "numbers", "stories"), allowed())
        assertEquals(setOf("letters"), allowed(OTHER_CHILD))
        assertEquals(emptyList(), waiting())
        assertEquals(listOf("numbers", "stories", "science"), waiting(OTHER_CHILD))
    }

    @Test
    fun aLimitChangeKeepsWhatWasAdded() = runTest {
        addChild(autoAdd = true)
        syncOk()
        val before = settings()
        update.setDailyLimit(CHILD, DailyLimit.Videos(10))

        assertEquals(before.copy(profile = before.profile.copy(dailyLimit = DailyLimit.Videos(10))), settings())
    }

    // Another age band

    @Test
    fun aNewAgeBandAppliesTheSameRules_autoAddOn() = runTest {
        addChild(autoAdd = true)
        syncOk()
        update.setCollectionAllowed(CHILD, "numbers", allowed = false)

        changeAge(CHILD, AgeBand.A9_12)

        assertEquals(AgeBand.A9_12, settings().profile.ageBand)
        assertEquals(setOf("letters", "stories", "science"), allowed())
        assertEquals(KnownCollection("science", autoAdded = true, newUntil = now + 7.days), settings().known["science"])
    }

    @Test
    fun aNewAgeBandAppliesTheSameRules_autoAddOff() = runTest {
        addChild(autoAdd = false)
        answer.notNow(CHILD, listOf("numbers", "stories"))

        changeAge(CHILD, AgeBand.A9_12)

        assertEquals(setOf("letters"), allowed())
        assertEquals(listOf("science"), waiting())
    }

    // The card

    @Test
    fun add_switchesOnOnlyWhatTheCardShowed() = runTest {
        addChild(autoAdd = false)
        // "stories" arrived after the card was drawn.
        answer.add(CHILD, listOf("numbers"))

        assertEquals(setOf("letters", "numbers"), allowed())
        assertEquals(KnownCollection("numbers", autoAdded = false, newUntil = now + 7.days), settings().known["numbers"])
        assertFalse(settings().profile.autoAddNewCollections)
        assertEquals(listOf("stories"), waiting())
        assertEquals(emptySet(), observe(CHILD).first().autoAddedIds)
    }

    @Test
    fun addAlways_switchesThemOnAndTurnsAutoAddOn() = runTest {
        addChild(autoAdd = false)
        answer.addAlways(CHILD, listOf("numbers", "stories"))

        assertEquals(setOf("letters", "numbers", "stories"), allowed())
        assertTrue(settings().profile.autoAddNewCollections)
        assertEquals(emptyList(), waiting())
        assertEquals(now + 7.days, settings().known["stories"]?.newUntil)
    }

    @Test
    fun notNow_onlyMarksThemKnown() = runTest {
        addChild(autoAdd = false)
        answer.notNow(CHILD, listOf("numbers", "stories"))

        assertEquals(setOf("letters"), allowed())
        assertEquals(KnownCollection("numbers"), settings().known["numbers"])
        assertFalse(settings().profile.autoAddNewCollections)
        assertEquals(emptyList(), waiting())
        syncOk()
        assertEquals(emptyList(), waiting())
    }

    @Test
    fun anAnswerDoesNotTouchWhatTheParentSwitchedOffInTheMeantime() = runTest {
        addChild(autoAdd = false)
        update.setCollectionAllowed(CHILD, "numbers", allowed = false)
        answer.add(CHILD, listOf("numbers", "stories"))

        assertEquals(setOf("letters", "stories"), allowed())
    }

    // The switches

    @Test
    fun autoAddSwitch_onAddsWhatIsNewNow_offSwitchesNothingOff() = runTest {
        addChild(autoAdd = false)
        setAutoAdd(CHILD, on = true)
        assertEquals(setOf("letters", "numbers", "stories"), allowed())
        assertEquals(setOf("numbers", "stories"), observe(CHILD).first().autoAddedIds)

        val on = settings()
        setAutoAdd(CHILD, on = false)
        assertEquals(on.copy(profile = on.profile.copy(autoAddNewCollections = false)), settings())
    }

    @Test
    fun aCollectionsOwnSwitchMakesItKnownAndDropsItsLabels() = runTest {
        addChild(autoAdd = false)
        update.setCollectionAllowed(CHILD, "numbers", allowed = true)
        assertEquals(KnownCollection("numbers"), settings().known["numbers"])
        assertEquals(listOf("stories"), waiting())

        setAutoAdd(CHILD, on = true)
        update.setCollectionAllowed(CHILD, "stories", allowed = false)
        assertEquals(KnownCollection("stories"), settings().known["stories"])
        assertEquals(emptySet(), observe(CHILD).first().autoAddedIds)
    }

    // Children from before the update

    @Test
    fun neutralWordingStaysUntilTheFirstCardIsAnswered() = runTest {
        addChild(autoAdd = false, neutral = true)
        syncOk()
        assertTrue(observe(CHILD).first().neutral)

        answer.notNow(CHILD, listOf("numbers", "stories"))
        assertFalse(observe(CHILD).first().neutral)
    }

    @Test
    fun neutralWordingEndsWhenNothingWasWaiting() = runTest {
        addChild(autoAdd = false, neutral = true)
        unpublish("numbers")
        unpublish("stories")
        syncOk()
        publishEverythingAgain()

        val status = observe(CHILD).first()
        assertFalse(status.neutral, "these really are new")
        assertEquals(2, status.waiting.size)
    }

    // The badge

    @Test
    fun openingACollectionEndsTheChildsBadgeButNotTheParentsLabel() = runTest {
        addChild(autoAdd = true)
        syncOk()
        markOpened(CHILD, "numbers")

        assertFalse(assertNotNull(settings().known["numbers"]).showsBadge(now))
        assertTrue(assertNotNull(settings().known["stories"]).showsBadge(now))
        assertEquals(setOf("numbers", "stories"), observe(CHILD).first().autoAddedIds)
    }

    @Test
    fun openingACollectionWithoutABadgeSavesNothing() = runTest {
        addChild(autoAdd = false)
        val before = settings()
        markOpened(CHILD, "letters")
        markOpened(CHILD, "numbers")
        markOpened("nobody", "letters")
        assertEquals(before, settings())
    }

    @Test
    fun badgeAndLabelEndAfterSevenDays() = runTest {
        addChild(autoAdd = true)
        syncOk()
        val numbers = assertNotNull(settings().known["numbers"])
        assertTrue(numbers.showsBadge(now + 7.days - 1.seconds))
        assertFalse(numbers.showsBadge(now + 7.days))

        clock.instant = now + 7.days
        assertEquals(emptySet(), observe(CHILD).first().autoAddedIds)
        assertEquals(setOf("letters", "numbers", "stories"), allowed())
    }
}
