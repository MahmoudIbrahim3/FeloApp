package com.mahmoud.feelo.core.data.db

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.room3.migration.Migration
import androidx.sqlite.execSQL
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@Database(
    entities = [
        ChildProfileEntity::class,
        ChildCollectionEntity::class,
        WatchEventEntity::class,
        FavoriteEntity::class,
        HiddenVideoEntity::class,
        ExtraGrantEntity::class,
        CachedCollectionEntity::class,
        CachedVideoEntity::class,
    ],
    // v2 (Phase 4): watch_events.position_sec for resume and progress bars.
    // v3 (Phase 5): cached_videos.server_updated_at for the incremental Supabase sync.
    // v4 (Phase 8): cached_collections.is_premium dropped (every video is free).
    // v5 (Phase 8): three age bands (3-5, 6-8, 9-12); dev data wiped, same tables.
    // v6: child_collections (what each parent already knows about) and the auto-add setting.
    // Migrations are hand-written (MIGRATION_1_2 … MIGRATION_5_6) so they don't depend on a 2.json
    // schema file being exported first.
    version = 6,
    exportSchema = true,
)
@ConstructedBy(FeeloDatabaseConstructor::class)
abstract class FeeloDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun watchHistoryDao(): WatchHistoryDao
    abstract fun favoritesDao(): FavoritesDao
    abstract fun hiddenVideosDao(): HiddenVideosDao
    abstract fun catalogDao(): CatalogDao

    companion object {
        const val FILE_NAME = "feelo.db"
    }
}

/** Implemented by the Room compiler for each platform. */
@Suppress("KotlinNoActualForExpect", "NO_ACTUAL_FOR_EXPECT", "EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect object FeeloDatabaseConstructor : RoomDatabaseConstructor<FeeloDatabase> {
    override fun initialize(): FeeloDatabase
}

/** v1 → v2: last playback position, for resume and progress bars. Old rows read as 0. */
internal val MIGRATION_1_2 = Migration(1, 2) { connection ->
    connection.execSQL("ALTER TABLE watch_events ADD COLUMN position_sec INTEGER NOT NULL DEFAULT 0")
}

/** v2 → v3: the server's updated_at per cached video. Old rows read as "" and are fetched again. */
internal val MIGRATION_2_3 = Migration(2, 3) { connection ->
    connection.execSQL("ALTER TABLE cached_videos ADD COLUMN server_updated_at TEXT NOT NULL DEFAULT ''")
}

/**
 * v3 → v4: no premium collections any more. SQLite 3.35+ (the bundled driver) drops the column in
 * place; the rest of the cached catalog stays.
 */
internal val MIGRATION_3_4 = Migration(3, 4) { connection ->
    connection.execSQL("ALTER TABLE cached_collections DROP COLUMN is_premium")
}

/**
 * v4 → v5: the four age bands became three (3-5, 6-8, 9-12). Saved children and the cached
 * catalog still hold the old values, which no longer parse. The app was not released yet, so
 * everything on the device goes: the next launch syncs the catalog again and, with no child
 * left, starts onboarding (prepareApp). Children's data first, then the children, then the cache.
 */
internal val MIGRATION_4_5 = Migration(4, 5) { connection ->
    listOf(
        "watch_events",
        "favorites",
        "hidden_videos",
        "extra_grants",
        "child_profiles",
        "cached_videos",
        "cached_collections",
    ).forEach { table -> connection.execSQL("DELETE FROM $table") }
}

/**
 * v5 → v6: new collections reach existing children. Everything saved stays as it is. For each
 * child auto-add is off, the collections switched on now are known, and the first card uses
 * neutral wording. SQL only: json_each reads the ids (the bundled SQLite has JSON built in), and
 * a value that is not valid JSON counts as no ids instead of failing the upgrade.
 */
internal val MIGRATION_5_6 = Migration(5, 6) { connection ->
    connection.execSQL("ALTER TABLE child_profiles ADD COLUMN auto_add_new_collections INTEGER NOT NULL DEFAULT 0")
    connection.execSQL("ALTER TABLE child_profiles ADD COLUMN neutral_new_card INTEGER NOT NULL DEFAULT 0")
    connection.execSQL("UPDATE child_profiles SET neutral_new_card = 1")
    connection.execSQL(
        "CREATE TABLE IF NOT EXISTS child_collections (child_id TEXT NOT NULL, collection_id TEXT NOT NULL, " +
            "auto_added INTEGER NOT NULL, new_until INTEGER, opened INTEGER NOT NULL, " +
            "PRIMARY KEY(child_id, collection_id))",
    )
    connection.execSQL(
        "INSERT OR IGNORE INTO child_collections (child_id, collection_id, auto_added, new_until, opened) " +
            "SELECT p.id, j.value, 0, NULL, 0 FROM child_profiles AS p, " +
            "json_each(CASE WHEN json_valid(p.allowed_collection_ids) THEN p.allowed_collection_ids ELSE '[]' END) AS j",
    )
}

/** Same driver, dispatcher and migrations on every platform: bundled SQLite, queries off the main thread. */
fun RoomDatabase.Builder<FeeloDatabase>.buildFeelo(): FeeloDatabase =
    setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
        .build()

/**
 * A fresh in-memory database (lost when closed). For tests and Compose previews; the app uses
 * the file database.
 */
fun inMemoryFeeloDatabase(): FeeloDatabase = inMemoryDatabaseBuilder().buildFeelo()

internal expect fun inMemoryDatabaseBuilder(): RoomDatabase.Builder<FeeloDatabase>
