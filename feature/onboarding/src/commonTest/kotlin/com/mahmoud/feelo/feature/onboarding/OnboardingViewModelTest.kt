package com.mahmoud.feelo.feature.onboarding

import app.cash.turbine.test
import com.mahmoud.feelo.core.domain.testing.FakeBillingRepository
import com.mahmoud.feelo.core.domain.testing.FakeCatalogRepository
import com.mahmoud.feelo.core.domain.testing.FakeHiddenVideosRepository
import com.mahmoud.feelo.core.domain.testing.FakeProfileRepository
import com.mahmoud.feelo.core.domain.testing.FakeSettingsRepository
import com.mahmoud.feelo.core.domain.testing.FixedClock
import com.mahmoud.feelo.core.domain.testing.SequentialIdGenerator
import com.mahmoud.feelo.core.domain.testing.collection
import com.mahmoud.feelo.core.domain.testing.runViewModelTest
import com.mahmoud.feelo.core.domain.testing.video
import com.mahmoud.feelo.core.domain.usecase.AddChildUseCase
import com.mahmoud.feelo.core.domain.usecase.ApplyNewCollectionsUseCase
import com.mahmoud.feelo.core.domain.usecase.CompleteOnboardingUseCase
import com.mahmoud.feelo.core.domain.usecase.GetCollectionsForAgeUseCase
import com.mahmoud.feelo.core.domain.usecase.SyncCatalogUseCase
import com.mahmoud.feelo.core.model.AgeBand
import com.mahmoud.feelo.core.model.ChildSettings
import com.mahmoud.feelo.core.model.DailyLimit
import com.mahmoud.feelo.core.model.KnownCollection
import com.mahmoud.feelo.core.model.LegalLinks
import kotlin.test.Test
import kotlin.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent

class OnboardingViewModelTest {

    private val catalog = FakeCatalogRepository(
        listOf(
            collection("letters", 1),
            collection("numbers", 2, ageBands = setOf(AgeBand.A6_8)),
            collection("stories", 3),
            collection("science", 4, ageBands = setOf(AgeBand.A9_12)),
        ),
        emptyList(),
    )
    private val profiles = FakeProfileRepository()
    private val settings = FakeSettingsRepository()
    private val billing = FakeBillingRepository()
    private val addChild = AddChildUseCase(profiles, settings, SequentialIdGenerator("kid-"), billing)

    private val clock = FixedClock(Instant.parse("2026-12-11T10:00:00Z"))
    private val syncCatalog = SyncCatalogUseCase(
        catalog,
        clock,
        ApplyNewCollectionsUseCase(catalog, profiles, FakeHiddenVideosRepository(), clock),
    )

    private val links = LegalLinks(terms = "https://example.com/terms", privacy = "https://example.com/privacy", supportEmail = "help@example.com")

    private fun TestScope.viewModel(mode: OnboardingMode = OnboardingMode.FirstRun) = OnboardingViewModel(
        mode,
        GetCollectionsForAgeUseCase(catalog),
        CompleteOnboardingUseCase(settings, addChild),
        addChild,
        syncCatalog,
        links,
    ).also { runCurrent() }

    private fun OnboardingViewModel.typePin(pin: String) {
        pin.forEach { onEvent(OnboardingEvent.PinDigit(it - '0')) }
    }

    @Test
    fun introSkipOrLastPage_opensThePinStep_andSavesNothing() = runViewModelTest {
        val vm = viewModel()
        vm.effects.test {
            // "تخطّي" and the last page's button both send StartClicked.
            vm.onEvent(OnboardingEvent.StartClicked)
            assertEquals(OnboardingEffect.OpenPin, awaitItem())
        }
        assertFalse(settings.onboardingDone.first())
        assertTrue(profiles.observeProfiles().first().isEmpty())
    }

    @Test
    fun pinMustBeEnteredTwiceTheSame_thenTheConsentStep() = runViewModelTest {
        val vm = viewModel()
        vm.effects.test {
            vm.typePin("2468")
            vm.onEvent(OnboardingEvent.PinNext)
            runCurrent()
            assertTrue(vm.state.value.pin.confirming)
            assertEquals("", vm.state.value.pin.entered)

            vm.typePin("2468")
            vm.onEvent(OnboardingEvent.PinNext)
            assertEquals(OnboardingEffect.OpenConsent, awaitItem())
        }
    }

    @Test
    fun consentStepOpensTheLinksAndAgreeingLeadsToTheChildStep() = runViewModelTest {
        val vm = viewModel()
        assertEquals(4, vm.state.value.totalSteps)
        assertEquals(2, vm.state.value.consentStep)
        assertEquals(3, vm.state.value.childStep)

        vm.effects.test {
            vm.onEvent(OnboardingEvent.PrivacyClicked)
            assertEquals(OnboardingEffect.OpenUrl("https://example.com/privacy"), awaitItem())
            vm.onEvent(OnboardingEvent.YouTubeTermsClicked)
            assertEquals(OnboardingEffect.OpenUrl(LegalLinks.YOUTUBE_TERMS), awaitItem())

            vm.onEvent(OnboardingEvent.ConsentAgreed)
            assertEquals(OnboardingEffect.OpenChild, awaitItem())
        }
        assertTrue(vm.state.value.consentAgreed)
        assertFalse(settings.consent.value, "nothing is saved before Finish")
    }

    @Test
    fun firstRunCannotFinishWithoutConsent() = runViewModelTest {
        val vm = viewModel()
        vm.onEvent(OnboardingEvent.NicknameChanged("عُمر"))
        vm.onEvent(OnboardingEvent.AgePicked(AgeBand.A6_8))
        runCurrent()
        assertFalse(vm.state.value.canFinish)

        vm.onEvent(OnboardingEvent.ConsentAgreed)
        runCurrent()
        assertTrue(vm.state.value.canFinish)
    }

    @Test
    fun mismatchedConfirmationStartsThePinOver() = runViewModelTest {
        val vm = viewModel()
        vm.typePin("2468")
        vm.onEvent(OnboardingEvent.PinNext)
        vm.typePin("1357")
        vm.onEvent(OnboardingEvent.PinNext)
        runCurrent()

        val pin = vm.state.value.pin
        assertTrue(pin.mismatch)
        assertFalse(pin.confirming)
        assertEquals("", pin.entered)
    }

    @Test
    fun pinStopsAtFourDigitsAndNextNeedsFour() = runViewModelTest {
        val vm = viewModel()
        vm.typePin("12345")
        runCurrent()
        assertEquals("1234", vm.state.value.pin.entered)

        vm.onEvent(OnboardingEvent.PinBackspace)
        vm.onEvent(OnboardingEvent.PinNext)
        runCurrent()
        assertFalse(vm.state.value.pin.confirming)
    }

    @Test
    fun backWhileConfirmingReturnsToTheFirstEntry() = runViewModelTest {
        val vm = viewModel()
        vm.typePin("2468")
        vm.onEvent(OnboardingEvent.PinNext)
        vm.onEvent(OnboardingEvent.PinBackClicked)
        runCurrent()
        assertFalse(vm.state.value.pin.confirming)
    }

    @Test
    fun ageBandPreSelectsAllItsCollectionsOnTheFreePlan() = runViewModelTest {
        val vm = viewModel()
        vm.onEvent(OnboardingEvent.AgePicked(AgeBand.A6_8))
        runCurrent()

        val options = vm.state.value.collections
        assertEquals(listOf("letters", "numbers", "stories"), options.map { it.collection.id })
        assertEquals(listOf(true, true, true), options.map { it.selected })
    }

    @Test
    fun collectionsCanBeToggledAndChangingTheAgeResetsTheChoice() = runViewModelTest {
        val vm = viewModel()
        vm.onEvent(OnboardingEvent.AgePicked(AgeBand.A6_8))
        runCurrent()
        vm.onEvent(OnboardingEvent.CollectionToggled("stories", on = false))
        vm.onEvent(OnboardingEvent.CollectionToggled("numbers", on = false))
        runCurrent()
        assertEquals(setOf("letters"), vm.state.value.collections.filter { it.selected }.map { it.collection.id }.toSet())

        vm.onEvent(OnboardingEvent.AgePicked(AgeBand.A9_12))
        runCurrent()
        assertEquals(listOf("letters", "stories", "science"), vm.state.value.collections.filter { it.selected }.map { it.collection.id })
    }

    @Test
    fun emptyCatalogIsFetchedAgainWhenTheCollectionsStepOpens_andRetryIsOffered() = runViewModelTest {
        val all = catalog.collections.value
        catalog.collections.value = emptyList()
        catalog.refreshError = IllegalStateException("offline")
        val vm = viewModel()
        vm.onEvent(OnboardingEvent.NicknameChanged("Logy"))
        vm.onEvent(OnboardingEvent.AgePicked(AgeBand.A6_8))
        runCurrent()

        vm.effects.test {
            vm.onEvent(OnboardingEvent.ChildNext)
            assertEquals(OnboardingEffect.OpenCollections, awaitItem())
        }
        runCurrent()
        assertEquals(1, catalog.refreshCalls)
        assertTrue(vm.state.value.catalogFailed)
        assertFalse(vm.state.value.catalogLoading)
        assertFalse(vm.state.value.canFinish)

        // Back online: "جرّب تاني" syncs, the collections arrive and are all pre-selected.
        catalog.refreshError = null
        vm.onEvent(OnboardingEvent.RetryCatalog)
        catalog.collections.value = all
        runCurrent()
        assertEquals(2, catalog.refreshCalls)
        assertFalse(vm.state.value.catalogFailed)
        assertEquals(listOf("letters", "numbers", "stories"), vm.state.value.collections.filter { it.selected }.map { it.collection.id })
    }

    @Test
    fun collectionsStepDoesNotFetchAgainWhenCollectionsAreCached() = runViewModelTest {
        val vm = viewModel()
        vm.onEvent(OnboardingEvent.NicknameChanged("عُمر"))
        vm.onEvent(OnboardingEvent.AgePicked(AgeBand.A6_8))
        runCurrent()
        vm.effects.test {
            vm.onEvent(OnboardingEvent.ChildNext)
            assertEquals(OnboardingEffect.OpenCollections, awaitItem())
        }
        runCurrent()
        assertEquals(0, catalog.refreshCalls)
    }

    @Test
    fun childStepNeedsANicknameAndAnAge() = runViewModelTest {
        val vm = viewModel()
        vm.onEvent(OnboardingEvent.NicknameChanged("   "))
        vm.onEvent(OnboardingEvent.AgePicked(AgeBand.A6_8))
        runCurrent()
        assertFalse(vm.state.value.canContinueChild)

        vm.onEvent(OnboardingEvent.NicknameChanged("عُمر"))
        runCurrent()
        assertTrue(vm.state.value.canContinueChild)
        assertEquals("ي", vm.state.value.initial)
    }

    @Test
    fun finishSavesEverythingAtOnceAndOpensChildMode() = runViewModelTest {
        val vm = viewModel()
        vm.typePin("2468")
        vm.onEvent(OnboardingEvent.PinNext)
        vm.typePin("2468")
        vm.onEvent(OnboardingEvent.PinNext)
        vm.onEvent(OnboardingEvent.ConsentAgreed)
        vm.onEvent(OnboardingEvent.NicknameChanged("عُمر"))
        vm.onEvent(OnboardingEvent.AgePicked(AgeBand.A6_8))
        vm.onEvent(OnboardingEvent.LimitChanged(DailyLimit.Minutes(30)))
        runCurrent()
        assertNull(settings.pin.value, "nothing is saved before Finish")

        vm.effects.test {
            assertEquals(OnboardingEffect.OpenConsent, awaitItem())
            assertEquals(OnboardingEffect.OpenChild, awaitItem())
            vm.onEvent(OnboardingEvent.FinishClicked)
            val finished = awaitItem() as OnboardingEffect.Finished

            assertTrue(settings.verifyPin("2468"))
            assertTrue(settings.consent.value)
            assertTrue(settings.onboardingDone.first())
            assertEquals(finished.childId, settings.activeChildId.first())
            val saved = assertNotNull(profiles.getProfile(finished.childId))
            assertEquals("عُمر", saved.nickname)
            assertEquals(DailyLimit.Minutes(30), saved.dailyLimit)
            assertEquals(setOf("letters", "numbers", "stories"), saved.allowedCollectionIds)
        }
        assertEquals("", vm.state.value.pin.entered, "the PIN is dropped from memory")
    }

    @Test
    fun addChildModeSkipsThePinAndDoesNotTouchOnboardingOrThePin() = runViewModelTest {
        settings.setPin("1111")
        val vm = viewModel(OnboardingMode.AddChild)
        assertEquals(2, vm.state.value.totalSteps)

        vm.onEvent(OnboardingEvent.NicknameChanged("مريم"))
        vm.onEvent(OnboardingEvent.AgePicked(AgeBand.A9_12))
        runCurrent()
        vm.effects.test {
            vm.onEvent(OnboardingEvent.FinishClicked)
            val finished = awaitItem() as OnboardingEffect.Finished
            assertEquals("مريم", profiles.getProfile(finished.childId)?.nickname)
        }
        assertTrue(settings.verifyPin("1111"))
        assertFalse(settings.onboardingDone.first())
    }

    @Test
    fun everyShownCollectionIsKnownAfterFinish_andAutoAddIsOn() = runViewModelTest {
        val vm = viewModel(OnboardingMode.AddChild)
        assertTrue(vm.state.value.autoAddNewCollections)
        vm.onEvent(OnboardingEvent.NicknameChanged("مريم"))
        vm.onEvent(OnboardingEvent.AgePicked(AgeBand.A6_8))
        runCurrent()
        vm.onEvent(OnboardingEvent.CollectionToggled("stories", on = false))
        runCurrent()

        val saved = finish(vm)
        assertTrue(saved.profile.autoAddNewCollections)
        assertEquals(setOf("letters", "numbers"), saved.profile.allowedCollectionIds)
        // Also the one that was switched off; none has a badge.
        assertEquals(listOf("letters", "numbers", "stories").associateWith { KnownCollection(it) }, saved.known)

        // So a later sync does not switch it back on, though there is something to watch in it.
        catalog.videos.value = listOf(video("S1", "stories", 1))
        syncCatalog()
        assertEquals(saved, profiles.settings(saved.profile.id))
    }

    @Test
    fun autoAddSwitchedOffInTheStepIsSaved() = runViewModelTest {
        val vm = viewModel(OnboardingMode.AddChild)
        vm.onEvent(OnboardingEvent.NicknameChanged("مريم"))
        vm.onEvent(OnboardingEvent.AgePicked(AgeBand.A6_8))
        vm.onEvent(OnboardingEvent.AutoAddChanged(on = false))
        runCurrent()
        assertFalse(vm.state.value.autoAddNewCollections)

        assertFalse(finish(vm).profile.autoAddNewCollections)
    }

    private suspend fun finish(vm: OnboardingViewModel): ChildSettings {
        var childId = ""
        vm.effects.test {
            vm.onEvent(OnboardingEvent.FinishClicked)
            childId = (awaitItem() as OnboardingEffect.Finished).childId
        }
        return assertNotNull(profiles.settings(childId))
    }
}
