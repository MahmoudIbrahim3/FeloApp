package com.mahmoud.feelo.feature.child.home

import com.mahmoud.feelo.core.domain.testing.CHILD
import com.mahmoud.feelo.core.domain.testing.child
import com.mahmoud.feelo.core.model.KnownCollection
import com.mahmoud.feelo.feature.child.collection.CollectionViewModel
import com.mahmoud.feelo.feature.child.testing.ChildFixture
import com.mahmoud.feelo.feature.child.testing.runViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent

@OptIn(ExperimentalCoroutinesApi::class)
class HomeNewCollectionsViewModelTest {

    private fun TestScope.home(f: ChildFixture) =
        HomeViewModel(CHILD, f.homeFeed, f.quota, f.observeNew).also { runCurrent() }

    private val HomeViewModel.content get() = assertIs<HomeUiState.Content>(state.value)

    @Test
    fun theParentsButtonHasADotWhileNewCollectionsWait() = runViewModelTest {
        val f = ChildFixture(this, child(allowed = setOf("letters", "numbers")))
        val vm = home(f)
        assertTrue(vm.content.parentHasNews)

        // The parent answers.
        f.profiles.edit(CHILD) { it.copy(known = it.known + ("stories" to KnownCollection("stories"))) }
        runCurrent()
        assertFalse(vm.content.parentHasNews)
    }

    @Test
    fun noDotWhenNothingWaitsOrAutoAddIsOn() = runViewModelTest {
        assertFalse(home(ChildFixture(this)).content.parentHasNews)

        val autoAdd = child(allowed = setOf("letters")).copy(autoAddNewCollections = true)
        assertFalse(home(ChildFixture(this, autoAdd)).content.parentHasNews)
    }

    @Test
    fun aNewCollectionComesFirstOnTheNextEntry_andOpeningItEndsTheBadge() = runViewModelTest {
        val f = ChildFixture(this, child(allowed = setOf("letters", "numbers")))
        val vm = home(f)
        f.profiles.edit(CHILD) {
            it.copy(
                profile = it.profile.copy(allowedCollectionIds = setOf("letters", "numbers", "stories")),
                known = it.known + ("stories" to KnownCollection("stories", autoAdded = true, newUntil = f.origin + 7.days)),
            )
        }
        runCurrent()
        assertEquals(listOf("letters", "numbers"), vm.content.collections.map { it.id })

        vm.onEvent(HomeEvent.Entered)
        runCurrent()
        assertEquals(listOf("stories", "letters", "numbers"), vm.content.collections.map { it.id })
        assertEquals(setOf("stories"), vm.content.newCollectionIds)

        CollectionViewModel(CHILD, "stories", f.getCollection, f.markOpened)
        runCurrent()
        assertEquals(emptySet(), vm.content.newCollectionIds)
    }
}
