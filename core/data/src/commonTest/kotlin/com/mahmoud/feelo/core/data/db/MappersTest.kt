package com.mahmoud.feelo.core.data.db

import com.mahmoud.feelo.core.data.catalog.FakeCatalogDataSource
import com.mahmoud.feelo.core.model.AgeBand
import com.mahmoud.feelo.core.model.ChildProfile
import com.mahmoud.feelo.core.model.ChildSettings
import com.mahmoud.feelo.core.model.DailyLimit
import com.mahmoud.feelo.core.model.Favorite
import com.mahmoud.feelo.core.model.KnownCollection
import com.mahmoud.feelo.core.model.WatchEvent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class MappersTest {

    private val instant = Instant.parse("2026-11-04T14:00:00.123Z")

    @Test
    fun profileRoundTripsBothLimitKinds() {
        val videos = ChildProfile("c1", "عُمر", 0xFFFFB627, AgeBand.A6_8, setOf("letters", "numbers"), DailyLimit.Videos(3))
        val minutes = videos.copy(id = "c2", ageBand = AgeBand.A9_12, allowedCollectionIds = emptySet(), dailyLimit = DailyLimit.Minutes(30))

        assertEquals(videos, videos.toEntity().toModel())
        assertEquals(minutes, minutes.toEntity().toModel())
        assertEquals("minutes", minutes.toEntity().limitType)
    }

    @Test
    fun newCollectionSettingsRoundTrip() {
        val profile = ChildProfile(
            "c1", "عُمر", 0xFFFFB627, AgeBand.A6_8, setOf("letters"), DailyLimit.Videos(3),
            autoAddNewCollections = true,
            neutralNewCard = true,
        )
        val known = listOf(
            KnownCollection("letters"),
            KnownCollection("numbers", autoAdded = true, newUntil = instant, opened = true),
        )

        val row = ChildSettingsRow(profile.toEntity(), known.map { it.toEntity("c1") })

        assertEquals(ChildSettings(profile, known.associateBy { it.collectionId }), row.toModel())
        assertEquals(listOf("c1", "c1"), row.known.map { it.childId })
    }

    @Test
    fun watchEventRoundTripsWithMillisecondPrecision() {
        val event = WatchEvent("e1", "c1", "REPLACE_L01", instant, 95, completed = false, countsTowardLimit = false)
        assertEquals(event, event.toEntity().toModel())
    }

    @Test
    fun favoriteRoundTrips() {
        val favorite = Favorite("c1", "REPLACE_L01", instant)
        assertEquals(favorite, favorite.toEntity().toModel())
    }

    @Test
    fun wholeFakeCatalogRoundTrips() {
        FakeCatalogDataSource.COLLECTIONS.forEach { assertEquals(it, it.toEntity().toModel()) }
        FakeCatalogDataSource.VIDEOS.forEach { assertEquals(it, it.toEntity().toModel()) }
    }

    @Test
    fun coverIsStoredAsTypedJson() {
        val letters = FakeCatalogDataSource.COLLECTIONS.first().toEntity()
        assertEquals("""{"bg":4294960816,"fg":4287257088,"mark":{"type":"glyph","text":"أ ب"}}""", letters.cover)
        assertEquals("""["3-5"]""", letters.ageBands)
    }
}
