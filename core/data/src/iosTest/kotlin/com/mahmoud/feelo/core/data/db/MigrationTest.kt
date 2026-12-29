package com.mahmoud.feelo.core.data.db

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.mahmoud.feelo.core.data.repository.RoomFavoritesRepository
import com.mahmoud.feelo.core.data.repository.RoomHiddenVideosRepository
import com.mahmoud.feelo.core.data.repository.RoomProfileRepository
import com.mahmoud.feelo.core.data.repository.RoomWatchHistoryRepository
import com.mahmoud.feelo.core.model.AgeBand
import com.mahmoud.feelo.core.model.ChildProfile
import com.mahmoud.feelo.core.model.ChildSettings
import com.mahmoud.feelo.core.model.DailyLimit
import com.mahmoud.feelo.core.model.KnownCollection
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID

/** Opens a real version 5 database file with the current code. Runs on the iOS simulator. */
class MigrationTest {

    private val path = "${NSTemporaryDirectory()}feelo-${NSUUID().UUIDString}.db"
    private var db: FeeloDatabase? = null

    @OptIn(ExperimentalForeignApi::class)
    @AfterTest
    fun tearDown() {
        db?.close()
        listOf("", "-wal", "-shm", ".lck").forEach { NSFileManager.defaultManager.removeItemAtPath(path + it, null) }
    }

    private fun createVersion5(vararg rows: String) {
        val connection = BundledSQLiteDriver().open(path)
        try {
            (VERSION_5 + rows).forEach { connection.execSQL(it) }
        } finally {
            connection.close()
        }
    }

    private fun open(): FeeloDatabase =
        Room.databaseBuilder<FeeloDatabase>(name = path, factory = { FeeloDatabaseConstructor.initialize() })
            .buildFeelo()
            .also { db = it }

    @Test
    fun version5To6_keepsEveryChoice_knowsWhatIsOn_andLeavesAutoAddOff() = runTest {
        createVersion5(
            "INSERT INTO child_profiles VALUES ('c1', 'عُمر', 4294948391, '6-8', '[\"letters\",\"numbers\"]', 'videos', 5)",
            "INSERT INTO child_profiles VALUES ('c2', 'مريم', 4280640473, '9-12', '[]', 'minutes', 30)",
        )
        val profiles = RoomProfileRepository(open())

        val omar = ChildProfile(
            "c1", "عُمر", 0xFFFFB627, AgeBand.A6_8, setOf("letters", "numbers"), DailyLimit.Videos(5),
            autoAddNewCollections = false,
            neutralNewCard = true,
        )
        assertEquals(
            ChildSettings(omar, mapOf("letters" to KnownCollection("letters"), "numbers" to KnownCollection("numbers"))),
            profiles.observeSettings("c1").first(),
        )
        val maryam = ChildProfile(
            "c2", "مريم", 0xFF2563D9, AgeBand.A9_12, emptySet(), DailyLimit.Minutes(30),
            autoAddNewCollections = false,
            neutralNewCard = true,
        )
        assertEquals(ChildSettings(maryam), profiles.observeSettings("c2").first())
    }

    @Test
    fun version5To6_keepsHistoryFavoritesHiddenAndGrants() = runTest {
        createVersion5(
            "INSERT INTO watch_events VALUES ('e1', 'c1', 'V1', 1000, 60, 1, 1, 60)",
            "INSERT INTO favorites VALUES ('c1', 'V1', 1000)",
            "INSERT INTO hidden_videos VALUES ('c1', 'V2', 1000)",
            "INSERT INTO extra_grants VALUES ('c1', '2026-11-04', 3)",
        )
        val db = open()

        val history = RoomWatchHistoryRepository(db.watchHistoryDao())
        val event = history.getEvents("c1", Instant.DISTANT_PAST, Instant.DISTANT_FUTURE).single()
        assertEquals("V1", event.youtubeId)
        assertEquals(60, event.watchedSec)
        assertTrue(RoomFavoritesRepository(db.favoritesDao()).isFavorite("c1", "V1"))
        assertEquals(setOf("V2"), RoomHiddenVideosRepository(db.hiddenVideosDao()).getHiddenIds("c1"))
        assertEquals(3, history.getExtraVideos("c1", LocalDate(2026, 11, 4)))
    }

    @Test
    fun version5To6_unreadableCollectionIdsDoNotStopTheUpgrade() = runTest {
        createVersion5(
            "INSERT INTO child_profiles VALUES ('bad', 'x', 1, '6-8', 'not json', 'videos', 3)",
            "INSERT INTO child_profiles VALUES ('c1', 'عُمر', 1, '6-8', '[\"letters\"]', 'videos', 3)",
        )
        val profiles = RoomProfileRepository(open())
        assertEquals(setOf("letters"), profiles.observeSettings("c1").first()?.known?.keys)
    }

    private companion object {
        /** From schemas/…/5.json. */
        val VERSION_5 = listOf(
            "CREATE TABLE child_profiles (id TEXT NOT NULL, nickname TEXT NOT NULL, avatar_color INTEGER NOT NULL, " +
                "age_band TEXT NOT NULL, allowed_collection_ids TEXT NOT NULL, limit_type TEXT NOT NULL, limit_value " +
                "INTEGER NOT NULL, PRIMARY KEY(id))",
            "CREATE TABLE watch_events (id TEXT NOT NULL, child_id TEXT NOT NULL, youtube_id TEXT NOT NULL, " +
                "started_at INTEGER NOT NULL, watched_sec INTEGER NOT NULL, completed INTEGER NOT NULL, " +
                "counts_toward_limit INTEGER NOT NULL, position_sec INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(id))",
            "CREATE INDEX index_watch_events_child_id_started_at ON watch_events (child_id, started_at)",
            "CREATE TABLE favorites (child_id TEXT NOT NULL, youtube_id TEXT NOT NULL, added_at INTEGER NOT NULL, " +
                "PRIMARY KEY(child_id, youtube_id))",
            "CREATE TABLE hidden_videos (child_id TEXT NOT NULL, youtube_id TEXT NOT NULL, hidden_at INTEGER NOT " +
                "NULL, PRIMARY KEY(child_id, youtube_id))",
            "CREATE TABLE extra_grants (child_id TEXT NOT NULL, date TEXT NOT NULL, videos INTEGER NOT NULL, PRIMARY " +
                "KEY(child_id, date))",
            "CREATE TABLE cached_collections (id TEXT NOT NULL, slug TEXT NOT NULL, title_ar TEXT NOT NULL, cover " +
                "TEXT NOT NULL, age_bands TEXT NOT NULL, sort_order INTEGER NOT NULL, PRIMARY KEY(id))",
            "CREATE TABLE cached_videos (youtube_id TEXT NOT NULL, collection_id TEXT NOT NULL, title_ar TEXT NOT " +
                "NULL, duration_sec INTEGER NOT NULL, thumbnail_url TEXT NOT NULL, tags TEXT NOT NULL, age_bands TEXT NOT " +
                "NULL, sort_order INTEGER NOT NULL, made_for_kids INTEGER NOT NULL, embeddable INTEGER NOT NULL, " +
                "refreshed_at INTEGER NOT NULL, server_updated_at TEXT NOT NULL DEFAULT '', PRIMARY KEY(youtube_id))",
            "CREATE INDEX index_cached_videos_collection_id ON cached_videos (collection_id)",
            "CREATE TABLE room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)",
            "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, " +
                "'d19d3daaaa5a1568dd17060fa89ab360')",
            "PRAGMA user_version = 5",
        )
    }
}
