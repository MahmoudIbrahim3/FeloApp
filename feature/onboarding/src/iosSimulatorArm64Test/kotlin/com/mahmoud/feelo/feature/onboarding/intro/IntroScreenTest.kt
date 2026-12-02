package com.mahmoud.feelo.feature.onboarding.intro

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.swipeRight
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import com.mahmoud.feelo.core.designsystem.theme.FeeloTheme
import com.mahmoud.feelo.core.designsystem.theme.ProvideRtl
import com.mahmoud.feelo.feature.onboarding.OnboardingEvent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Compose UI tests of the intro. They run on the iOS simulator only
 * (`./gradlew :feature:onboarding:iosSimulatorArm64Test`).
 */
@OptIn(ExperimentalTestApi::class)
class IntroScreenTest {

    /** RTL and the Feelo theme like the app, plus a root back dispatcher for the pager's back handler. */
    @Composable
    private fun Host(onEvent: (OnboardingEvent) -> Unit) {
        val owner = rememberNavigationEventDispatcherOwner(parent = null)
        CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
            ProvideRtl { FeeloTheme { IntroScreen(onEvent = onEvent) } }
        }
    }

    @Test
    fun thePagerHasFourPages_andSkipHidesOnTheLastOne() = runComposeUiTest {
        val events = mutableListOf<OnboardingEvent>()
        setContent { Host { events += it } }

        onNodeWithTag(IntroTestTags.page(0)).assertIsDisplayed()
        onNodeWithTag(IntroTestTags.SKIP).assertIsDisplayed()

        for (page in 1 until INTRO_PAGE_COUNT) {
            onNodeWithTag(IntroTestTags.PRIMARY).performClick()
            waitForIdle()
            onNodeWithTag(IntroTestTags.page(page)).assertIsDisplayed()
        }

        // Page 4: no skip, and the button leaves for the PIN step instead of a 5th page.
        onNodeWithTag(IntroTestTags.SKIP).assertDoesNotExist()
        assertTrue(events.isEmpty())
        onNodeWithTag(IntroTestTags.PRIMARY).performClick()
        waitForIdle()
        onNodeWithTag(IntroTestTags.page(INTRO_PAGE_COUNT)).assertDoesNotExist()
        assertEquals(listOf<OnboardingEvent>(OnboardingEvent.StartClicked), events)
    }

    @Test
    fun skipOpensThePinStep() = runComposeUiTest {
        val events = mutableListOf<OnboardingEvent>()
        setContent { Host { events += it } }

        onNodeWithTag(IntroTestTags.SKIP).performClick()

        assertEquals(listOf<OnboardingEvent>(OnboardingEvent.StartClicked), events)
    }

    @Test
    fun inRtl_swipingTowardTheRightShowsTheNextPage() = runComposeUiTest {
        setContent { Host {} }

        // Page 1 sits on the right and the next page comes in from the left.
        onNodeWithTag(IntroTestTags.PAGER).performTouchInput { swipeRight() }
        waitForIdle()

        onNodeWithTag(IntroTestTags.page(1)).assertIsDisplayed()
    }
}
