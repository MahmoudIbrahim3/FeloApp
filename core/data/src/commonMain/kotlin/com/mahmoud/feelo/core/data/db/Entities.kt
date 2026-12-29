package com.mahmoud.feelo.core.data.db

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Relation

// Plain columns only; JSON and enum mapping happens in Mappers.kt so the schema stays obvious.
// Instants are epoch milliseconds, dates are ISO strings (2026-11-04).

@Entity(tableName = "child_profiles")
data class ChildProfileEntity(
    @PrimaryKey val id: String,
    val nickname: String,
    @ColumnInfo(name = "avatar_color") val avatarColor: Long,
    @ColumnInfo(name = "age_band") val ageBand: String,
    /** JSON array of collection ids. */
    @ColumnInfo(name = "allowed_collection_ids") val allowedCollectionIds: String,
    /** "videos" or "minutes". */
    @ColumnInfo(name = "limit_type") val limitType: String,
    @ColumnInfo(name = "limit_value") val limitValue: Int,
    /** Added in v6. Off for children from before v6. */
    @ColumnInfo(name = "auto_add_new_collections", defaultValue = "0") val autoAddNewCollections: Boolean = false,
    /** Added in v6. On only for children from before v6, until their first new-collections card is answered. */
    @ColumnInfo(name = "neutral_new_card", defaultValue = "0") val neutralNewCard: Boolean = false,
)

/** Added in v6. A row = the collection is known to this child's parent. Being switched on stays in child_profiles. */
@Entity(tableName = "child_collections", primaryKeys = ["child_id", "collection_id"])
data class ChildCollectionEntity(
    @ColumnInfo(name = "child_id") val childId: String,
    @ColumnInfo(name = "collection_id") val collectionId: String,
    @ColumnInfo(name = "auto_added") val autoAdded: Boolean,
    @ColumnInfo(name = "new_until") val newUntil: Long?,
    val opened: Boolean,
)

/** One child with their known collections, always read in one transaction. */
data class ChildSettingsRow(
    @Embedded val profile: ChildProfileEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["child_id"]) val known: List<ChildCollectionEntity>,
)

@Entity(
    tableName = "watch_events",
    indices = [Index(value = ["child_id", "started_at"])],
)
data class WatchEventEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "child_id") val childId: String,
    @ColumnInfo(name = "youtube_id") val youtubeId: String,
    @ColumnInfo(name = "started_at") val startedAt: Long,
    @ColumnInfo(name = "watched_sec") val watchedSec: Int,
    val completed: Boolean,
    @ColumnInfo(name = "counts_toward_limit") val countsTowardLimit: Boolean,
    /** Added in v2 (real player): last playback position. Old rows read as 0. */
    @ColumnInfo(name = "position_sec", defaultValue = "0") val positionSec: Int = 0,
)

@Entity(tableName = "favorites", primaryKeys = ["child_id", "youtube_id"])
data class FavoriteEntity(
    @ColumnInfo(name = "child_id") val childId: String,
    @ColumnInfo(name = "youtube_id") val youtubeId: String,
    @ColumnInfo(name = "added_at") val addedAt: Long,
)

@Entity(tableName = "hidden_videos", primaryKeys = ["child_id", "youtube_id"])
data class HiddenVideoEntity(
    @ColumnInfo(name = "child_id") val childId: String,
    @ColumnInfo(name = "youtube_id") val youtubeId: String,
    @ColumnInfo(name = "hidden_at") val hiddenAt: Long,
)

@Entity(tableName = "extra_grants", primaryKeys = ["child_id", "date"])
data class ExtraGrantEntity(
    @ColumnInfo(name = "child_id") val childId: String,
    val date: String,
    val videos: Int,
)

@Entity(tableName = "cached_collections")
data class CachedCollectionEntity(
    @PrimaryKey val id: String,
    val slug: String,
    @ColumnInfo(name = "title_ar") val titleAr: String,
    /** JSON CoverStyle. */
    val cover: String,
    /** JSON array of AgeBand. */
    @ColumnInfo(name = "age_bands") val ageBands: String,
    @ColumnInfo(name = "sort_order") val sortOrder: Int,
)

@Entity(
    tableName = "cached_videos",
    indices = [Index(value = ["collection_id"])],
)
data class CachedVideoEntity(
    @PrimaryKey @ColumnInfo(name = "youtube_id") val youtubeId: String,
    @ColumnInfo(name = "collection_id") val collectionId: String,
    @ColumnInfo(name = "title_ar") val titleAr: String,
    @ColumnInfo(name = "duration_sec") val durationSec: Int,
    @ColumnInfo(name = "thumbnail_url") val thumbnailUrl: String,
    /** JSON array of Arabic tag labels. */
    val tags: String,
    /** JSON array of AgeBand. */
    @ColumnInfo(name = "age_bands") val ageBands: String,
    @ColumnInfo(name = "sort_order") val sortOrder: Int,
    @ColumnInfo(name = "made_for_kids") val madeForKids: Boolean,
    val embeddable: Boolean,
    @ColumnInfo(name = "refreshed_at") val refreshedAt: Long,
    /**
     * Added in v3 (Supabase sync): the server's `updated_at`, compared as a string to find changed
     * rows. Rows from before v3 read as "" and are fetched again.
     */
    @ColumnInfo(name = "server_updated_at", defaultValue = "''") val serverUpdatedAt: String = "",
)

/** One cached video's id and server stamp, for the sync diff. */
data class CachedVideoStamp(
    @ColumnInfo(name = "youtube_id") val youtubeId: String,
    @ColumnInfo(name = "server_updated_at") val serverUpdatedAt: String,
)
