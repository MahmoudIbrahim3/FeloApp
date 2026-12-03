package com.mahmoud.feelo.core.domain.usecase

import com.mahmoud.feelo.core.domain.testing.FakeCatalogRepository
import com.mahmoud.feelo.core.domain.testing.video
import com.mahmoud.feelo.core.model.AgeBand
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class CountCollectionVideosUseCaseTest {

    @Test
    fun countsOnlyVideosTheAgeBandCanWatch() = runTest {
        val catalog = FakeCatalogRepository(
            videos = listOf(
                video("L1", "letters", 1),
                video("L2", "letters", 2),
                video("L3", "letters", 3, ageBands = setOf(AgeBand.A9_12)),
                video("L4", "letters", 4, embeddable = false),
                video("L5", "letters", 5, madeForKids = false),
                video("S1", "science", 1, ageBands = setOf(AgeBand.A9_12)),
                video("N1", "numbers", 1),
            ),
        )

        val counts = CountCollectionVideosUseCase(catalog)(AgeBand.A6_8).first()

        // science has nothing for 6–8, so it has no entry (the dashboard shows 0).
        assertEquals(mapOf("letters" to 2, "numbers" to 1), counts)
    }
}
