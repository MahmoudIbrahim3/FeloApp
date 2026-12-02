package com.mahmoud.feelo.feature.onboarding.intro

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IntroFlowTest {

    @Test
    fun theIntroHasFourPages() {
        assertEquals(4, INTRO_PAGE_COUNT)
    }

    @Test
    fun nextGoesToTheFollowingPage_onPagesOneToThree() {
        assertEquals(IntroAction.GoToPage(1), IntroFlow.onPrimary(0))
        assertEquals(IntroAction.GoToPage(2), IntroFlow.onPrimary(1))
        assertEquals(IntroAction.GoToPage(3), IntroFlow.onPrimary(2))
    }

    @Test
    fun theLastPageButtonOpensThePinStep() {
        assertEquals(IntroAction.OpenPin, IntroFlow.onPrimary(INTRO_PAGE_COUNT - 1))
    }

    @Test
    fun skipOpensThePinStep() {
        assertEquals(IntroAction.OpenPin, IntroFlow.onSkip())
    }

    @Test
    fun skipShowsOnPagesOneToThree_andHidesOnTheLastPage() {
        assertTrue(IntroFlow.showsSkip(0))
        assertTrue(IntroFlow.showsSkip(1))
        assertTrue(IntroFlow.showsSkip(2))
        assertFalse(IntroFlow.showsSkip(3))
    }

    @Test
    fun backGoesToThePreviousPage_onPagesTwoToFour() {
        assertEquals(IntroAction.GoToPage(0), IntroFlow.onBack(1))
        assertEquals(IntroAction.GoToPage(1), IntroFlow.onBack(2))
        assertEquals(IntroAction.GoToPage(2), IntroFlow.onBack(3))
        assertTrue(IntroFlow.handlesBack(3))
    }

    @Test
    fun backOnTheFirstPageIsLeftToTheSystem() {
        assertNull(IntroFlow.onBack(0))
        assertFalse(IntroFlow.handlesBack(0))
    }
}
