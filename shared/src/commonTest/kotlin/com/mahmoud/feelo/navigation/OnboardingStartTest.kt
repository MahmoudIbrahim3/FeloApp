package com.mahmoud.feelo.navigation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/**
 * Where onboarding starts. These check the start destinations the nav graphs use
 * (`onboardingGraph` and the Add child graph), not a running NavHost.
 */
class OnboardingStartTest {

    @Test
    fun onboardingNotDone_opensTheOnboardingGraph_whichStartsWithTheIntro() {
        assertEquals(OnboardingGraph, startDestinationFor(AppStart.Onboarding))
        assertEquals(OnboardingIntroDest, OnboardingStartDest)
    }

    @Test
    fun onboardingDone_opensChildHome() {
        assertEquals(HomeDest("kid-1"), startDestinationFor(AppStart.Child("kid-1")))
    }

    @Test
    fun addChild_skipsTheIntro() {
        assertEquals(AddChildDetailsDest, AddChildStartDest)
        assertNotEquals<Any>(OnboardingIntroDest, AddChildStartDest)
    }
}
