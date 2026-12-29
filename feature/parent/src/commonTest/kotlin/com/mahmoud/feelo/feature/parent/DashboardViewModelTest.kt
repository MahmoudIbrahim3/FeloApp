package com.mahmoud.feelo.feature.parent

import app.cash.turbine.test
import com.mahmoud.feelo.core.domain.testing.CHILD
import com.mahmoud.feelo.core.domain.testing.Catalog
import com.mahmoud.feelo.core.domain.testing.FULL
import com.mahmoud.feelo.core.domain.testing.FakeBillingRepository
import com.mahmoud.feelo.core.domain.testing.FakeHiddenVideosRepository
import com.mahmoud.feelo.core.domain.testing.FakeProfileRepository
import com.mahmoud.feelo.core.domain.testing.FakeSettingsRepository
import com.mahmoud.feelo.core.domain.testing.FakeWatchHistoryRepository
import com.mahmoud.feelo.core.domain.testing.KUWAIT
import com.mahmoud.feelo.core.domain.testing.OTHER_CHILD
import com.mahmoud.feelo.core.domain.testing.TestClock
import com.mahmoud.feelo.core.domain.testing.child
import com.mahmoud.feelo.core.domain.testing.kuwait
import com.mahmoud.feelo.core.domain.testing.runViewModelTest
import com.mahmoud.feelo.core.domain.usecase.AnswerNewCollectionsUseCase
import com.mahmoud.feelo.core.domain.usecase.ConnectBillingUseCase
import com.mahmoud.feelo.core.domain.usecase.CountCollectionVideosUseCase
import com.mahmoud.feelo.core.domain.usecase.GetCollectionsForAgeUseCase
import com.mahmoud.feelo.core.domain.usecase.GetDailyQuotaUseCase
import com.mahmoud.feelo.core.domain.usecase.GrantExtraVideosUseCase
import com.mahmoud.feelo.core.domain.usecase.ObserveNewCollectionsUseCase
import com.mahmoud.feelo.core.domain.usecase.RemoveVideoTodayUseCase
import com.mahmoud.feelo.core.domain.usecase.ObserveAccessUseCase
import com.mahmoud.feelo.core.domain.usecase.SetAutoAddUseCase
import com.mahmoud.feelo.core.domain.usecase.UpdateChildSettingsUseCase
import com.mahmoud.feelo.core.model.AgeBand
import com.mahmoud.feelo.core.model.DailyLimit
import com.mahmoud.feelo.core.model.Entitlement
import com.mahmoud.feelo.feature.parent.dashboard.AddChildAction
import com.mahmoud.feelo.feature.parent.dashboard.CollectionLabel
import com.mahmoud.feelo.feature.parent.dashboard.DashboardEffect
import com.mahmoud.feelo.feature.parent.dashboard.DashboardEvent
import com.mahmoud.feelo.feature.parent.dashboard.DashboardUiState
import com.mahmoud.feelo.feature.parent.dashboard.DashboardViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent

class DashboardViewModelTest {

    private val catalog = Catalog.repository()
    private val profiles = FakeProfileRepository(
        child(DailyLimit.Videos(3), allowed = setOf("letters", "numbers")),
        child(DailyLimit.Minutes(30), ageBand = AgeBand.A9_12, id = OTHER_CHILD),
    )
    private val settings = FakeSettingsRepository(pin = "2468", onboardingDone = true, activeChildId = CHILD)
    private val history = FakeWatchHistoryRepository()
    private val hidden = FakeHiddenVideosRepository()

    /** Subscribed by default: the older tests use both children. */
    private val billing = FakeBillingRepository(FULL)

    private fun TestScope.dashboard(): Pair<DashboardViewModel, GetDailyQuotaUseCase> {
        val clock = TestClock(testScheduler, kuwait(2026, 11, 4, 17, 0))
        val quota = GetDailyQuotaUseCase(profiles, history, clock, KUWAIT)
        val vm = DashboardViewModel(
            profiles,
            settings,
            quota,
            GetCollectionsForAgeUseCase(catalog),
            UpdateChildSettingsUseCase(profiles, catalog),
            GrantExtraVideosUseCase(history, clock, KUWAIT),
            RemoveVideoTodayUseCase(quota, history, clock, KUWAIT),
            ObserveAccessUseCase(billing, profiles),
            ConnectBillingUseCase(billing, settings, clock),
            CountCollectionVideosUseCase(catalog),
            ObserveNewCollectionsUseCase(catalog, profiles, hidden, clock),
            AnswerNewCollectionsUseCase(catalog, profiles, hidden, clock),
            SetAutoAddUseCase(catalog, profiles, hidden, clock),
        )
        runCurrent()
        return vm to quota
    }

    private val DashboardViewModel.content get() = assertIs<DashboardUiState.Content>(state.value)

    @Test
    fun showsTheActiveChildWithCollectionsOfItsAge() = runViewModelTest {
        val (vm, _) = dashboard()
        assertEquals(CHILD, vm.content.selected.id)
        assertEquals(2, vm.content.children.size)
        assertEquals(listOf("letters", "numbers", "stories"), vm.content.collections.map { it.collection.id })
        assertEquals(listOf(true, true, false), vm.content.collections.map { it.allowed })
    }

    @Test
    fun changingTheLimitUpdatesTheChildsQuotaAtOnce() = runViewModelTest {
        val (vm, quota) = dashboard()
        vm.onEvent(DashboardEvent.LimitChanged(DailyLimit.Videos(10)))
        runCurrent()

        assertEquals(DailyLimit.Videos(10), vm.content.selected.dailyLimit)
        // The same flow child Home reads.
        assertEquals(10, quota(CHILD).first().total)
    }

    @Test
    fun togglingACollectionIsSavedOnTheProfile() = runViewModelTest {
        val (vm, _) = dashboard()
        vm.onEvent(DashboardEvent.CollectionToggled("numbers", allowed = false))
        vm.onEvent(DashboardEvent.CollectionToggled("stories", allowed = true))
        runCurrent()

        assertEquals(setOf("letters", "stories"), profiles.getProfile(CHILD)?.allowedCollectionIds)
        assertEquals(listOf(true, false, true), vm.content.collections.map { it.allowed })
    }

    @Test
    fun grantAddsToTodaysTotal() = runViewModelTest {
        val (vm, _) = dashboard()
        vm.onEvent(DashboardEvent.GrantExtra(3))
        runCurrent()
        assertEquals(6, vm.content.quota.total)
        assertEquals(3, vm.content.quota.extraVideosGranted)
    }

    @Test
    fun removeTakesOneVideoOffToday_andUndoesAGrant() = runViewModelTest {
        val (vm, _) = dashboard()
        vm.onEvent(DashboardEvent.GrantExtra(1))
        runCurrent()
        vm.onEvent(DashboardEvent.RemoveVideo)
        runCurrent()
        assertEquals(3, vm.content.quota.total)

        vm.onEvent(DashboardEvent.RemoveVideo)
        runCurrent()
        assertEquals(2, vm.content.quota.total)
        assertEquals(-1, vm.content.quota.extraVideosGranted)
        // Today only: the daily limit itself does not change.
        assertEquals(DailyLimit.Videos(3), vm.content.selected.dailyLimit)
    }

    @Test
    fun aNewLimitDropsTodaysReductionButKeepsExtras() = runViewModelTest {
        val (vm, _) = dashboard()
        vm.onEvent(DashboardEvent.RemoveVideo)
        runCurrent()
        vm.onEvent(DashboardEvent.LimitChanged(DailyLimit.Videos(5)))
        runCurrent()
        assertEquals(5, vm.content.quota.total)

        vm.onEvent(DashboardEvent.GrantExtra(3))
        runCurrent()
        vm.onEvent(DashboardEvent.LimitChanged(DailyLimit.Videos(10)))
        runCurrent()
        assertEquals(13, vm.content.quota.total)
    }

    @Test
    fun switchingChildMakesItTheActiveChild() = runViewModelTest {
        val (vm, _) = dashboard()
        vm.onEvent(DashboardEvent.SelectChild(OTHER_CHILD))
        runCurrent()

        assertEquals(OTHER_CHILD, settings.activeChildId.first())
        assertEquals(OTHER_CHILD, vm.content.selected.id)
        assertEquals(listOf("letters", "numbers", "stories", "science"), vm.content.collections.map { it.collection.id })
    }

    @Test
    fun freeLocksTheSecondChild_andItAndAddChildOpenThePaywall() = runViewModelTest {
        billing.entitlement.value = Entitlement.Free
        val (vm, _) = dashboard()

        assertEquals(setOf(OTHER_CHILD), vm.content.lockedChildIds)
        assertEquals(AddChildAction.Subscribe, vm.content.addChild)
        assertFalse(vm.content.isSubscribed)

        vm.effects.test {
            vm.onEvent(DashboardEvent.SelectChild(OTHER_CHILD))
            assertEquals(DashboardEffect.OpenSubscription, awaitItem())
            vm.onEvent(DashboardEvent.AddChildClicked)
            assertEquals(DashboardEffect.OpenSubscription, awaitItem())
        }
        runCurrent()
        assertEquals(CHILD, settings.activeChildId.first())
    }

    @Test
    fun freeCanSwitchOnAnyCollection() = runViewModelTest {
        billing.entitlement.value = Entitlement.Free
        val (vm, _) = dashboard()

        vm.onEvent(DashboardEvent.CollectionToggled("stories", allowed = true))
        runCurrent()
        assertEquals(setOf("letters", "numbers", "stories"), profiles.getProfile(CHILD)?.allowedCollectionIds)
        assertTrue(vm.content.collections.first { it.collection.id == "stories" }.allowed)
    }

    @Test
    fun theDashboardConnectsToTheStoreOnlyAfterConsent() = runViewModelTest {
        dashboard()
        assertEquals(0, billing.startCalls)

        settings.setConsentGiven(true)
        dashboard()
        assertEquals(1, billing.startCalls)
    }

    @Test
    fun aLockedActiveChildFallsBackToTheFirst() = runViewModelTest {
        settings.setActiveChildId(OTHER_CHILD)
        billing.entitlement.value = Entitlement.Free
        val (vm, _) = dashboard()
        runCurrent()

        assertEquals(CHILD, vm.content.selected.id)
        assertEquals(CHILD, settings.activeChildId.first())
    }

    @Test
    fun fullAtFourChildrenHidesAddChild() = runViewModelTest {
        profiles.upsert(child(id = "c3"))
        profiles.upsert(child(id = "c4"))
        val (vm, _) = dashboard()

        assertTrue(vm.content.isSubscribed)
        assertEquals(AddChildAction.Hidden, vm.content.addChild)
        assertTrue(vm.content.lockedChildIds.isEmpty())
    }

    // New collections. In this fixture "stories" is off and not known, so it is new for CHILD.

    private fun DashboardViewModel.labels() = content.collections.associate { it.collection.id to it.label }

    @Test
    fun aNewCollectionShowsTheCardAndALabelOnItsRow() = runViewModelTest {
        val (vm, _) = dashboard()

        val card = assertNotNull(vm.content.newCollections)
        assertEquals(listOf("stories"), card.collections.map { it.id })
        assertFalse(card.neutral)
        assertEquals(mapOf("letters" to null, "numbers" to null, "stories" to CollectionLabel.New), vm.labels())
    }

    @Test
    fun aChildFromBeforeTheUpdateGetsNeutralWording() = runViewModelTest {
        profiles.upsert(child(allowed = setOf("letters", "numbers")).copy(neutralNewCard = true))
        val (vm, _) = dashboard()
        assertEquals(true, vm.content.newCollections?.neutral)
    }

    @Test
    fun addThemSwitchesTheCardsCollectionsOnAndKeepsAutoAddOff() = runViewModelTest {
        val (vm, _) = dashboard()
        vm.onEvent(DashboardEvent.AddNewClicked)
        runCurrent()

        assertNull(vm.content.newCollections)
        assertEquals(setOf("letters", "numbers", "stories"), vm.content.selected.allowedCollectionIds)
        assertFalse(vm.content.selected.autoAddNewCollections)
        // Added by the parent, not by itself.
        assertNull(vm.labels()["stories"])
    }

    @Test
    fun alwaysAddAlsoTurnsAutoAddOn() = runViewModelTest {
        val (vm, _) = dashboard()
        vm.onEvent(DashboardEvent.AlwaysAddNewClicked)
        runCurrent()

        assertNull(vm.content.newCollections)
        assertEquals(setOf("letters", "numbers", "stories"), vm.content.selected.allowedCollectionIds)
        assertTrue(vm.content.selected.autoAddNewCollections)
    }

    @Test
    fun notNowHidesTheCardAndSwitchesNothingOn() = runViewModelTest {
        val (vm, _) = dashboard()
        vm.onEvent(DashboardEvent.NotNowClicked)
        runCurrent()

        assertNull(vm.content.newCollections)
        assertNull(vm.labels()["stories"])
        assertEquals(setOf("letters", "numbers"), vm.content.selected.allowedCollectionIds)
    }

    @Test
    fun theAutoAddSwitchAddsWhatIsNew_andOffSwitchesNothingOff() = runViewModelTest {
        val (vm, _) = dashboard()
        vm.onEvent(DashboardEvent.AutoAddChanged(on = true))
        runCurrent()

        assertTrue(vm.content.selected.autoAddNewCollections)
        assertNull(vm.content.newCollections)
        assertEquals(CollectionLabel.AutoAdded, vm.labels()["stories"])

        vm.onEvent(DashboardEvent.AutoAddChanged(on = false))
        runCurrent()
        assertFalse(vm.content.selected.autoAddNewCollections)
        assertEquals(setOf("letters", "numbers", "stories"), vm.content.selected.allowedCollectionIds)
    }

    @Test
    fun theCollectionsOwnSwitchAlsoAnswersTheCard() = runViewModelTest {
        val (vm, _) = dashboard()
        vm.onEvent(DashboardEvent.CollectionToggled("stories", allowed = true))
        runCurrent()
        assertNull(vm.content.newCollections)

        // Off again: the parent has decided, so it is not offered as new.
        vm.onEvent(DashboardEvent.CollectionToggled("stories", allowed = false))
        runCurrent()
        assertNull(vm.content.newCollections)
        assertNull(vm.labels()["stories"])
    }

    @Test
    fun theCardAndTheSwitchChangeOnlyTheSelectedChild() = runViewModelTest {
        val before = profiles.settings(OTHER_CHILD)
        val (vm, _) = dashboard()
        vm.onEvent(DashboardEvent.AlwaysAddNewClicked)
        runCurrent()
        assertEquals(before, profiles.settings(OTHER_CHILD))
    }

    @Test
    fun aboutOpensTheAboutScreen() = runViewModelTest {
        val (vm, _) = dashboard()
        vm.effects.test {
            vm.onEvent(DashboardEvent.AboutClicked)
            assertEquals(DashboardEffect.OpenAbout, awaitItem())
        }
    }
}
