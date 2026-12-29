package com.mahmoud.feelo.core.domain.catalog

import com.mahmoud.feelo.core.domain.repository.CatalogRepository
import com.mahmoud.feelo.core.domain.repository.HiddenVideosRepository
import com.mahmoud.feelo.core.model.ChildSettings
import com.mahmoud.feelo.core.model.Collection
import com.mahmoud.feelo.core.model.KnownCollection
import com.mahmoud.feelo.core.model.Video
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlinx.coroutines.flow.first

/** How long a newly added collection keeps its "جديد" badge and "اتضافت تلقائيًا" label. */
internal val NEW_COLLECTION_PERIOD = 7.days

/** The cached catalog as one child could be offered it. The single place that decides what is "new". */
internal class OfferedCatalog(
    private val collections: List<Collection>,
    private val videos: List<Video>,
    private val hiddenIds: Set<String>,
) {
    /**
     * New for this child: published, right for their age, with at least one video they could
     * watch, not switched on, and not known to the parent yet. In catalog order.
     */
    fun newFor(child: ChildSettings): List<Collection> {
        val everything = child.profile.copy(allowedCollectionIds = collections.mapTo(HashSet()) { it.id })
        val visible = VisibleCatalog.of(everything, collections, videos, hiddenIds)
        return visible.collections.filter {
            it.id in visible.videosByCollection && it.id !in child.profile.allowedCollectionIds && it.id !in child.known
        }
    }

    /**
     * What a catalog sync or a new age band means for a child. Auto-add on: new collections are
     * switched on. Off: nothing is, they wait for the parent. Applying it twice changes nothing more.
     */
    fun applyTo(child: ChildSettings, now: Instant): ChildSettings {
        val new = newFor(child)
        return when {
            // Nothing was waiting from before v6, so the next card really is about new collections.
            new.isEmpty() -> child.copy(profile = child.profile.copy(neutralNewCard = false))
            child.profile.autoAddNewCollections -> child.addNew(new.map { it.id }, automatically = true, now = now)
            else -> child
        }
    }

    /** Auto-add on, starting with what is new right now. */
    fun turnOnAutoAdd(child: ChildSettings, now: Instant): ChildSettings =
        applyTo(child.copy(profile = child.profile.copy(autoAddNewCollections = true, neutralNewCard = false)), now)

    companion object {
        suspend fun read(catalog: CatalogRepository, hidden: HiddenVideosRepository, childId: String) = OfferedCatalog(
            collections = catalog.observeCollections().first(),
            videos = catalog.observeVideos().first(),
            hiddenIds = hidden.getHiddenIds(childId),
        )
    }
}

/** Switches new collections on, with their badge. Ids the parent already knows about are left alone. */
internal fun ChildSettings.addNew(collectionIds: List<String>, automatically: Boolean, now: Instant): ChildSettings {
    val ids = collectionIds.filter { it !in known }
    return copy(
        profile = profile.copy(allowedCollectionIds = profile.allowedCollectionIds + ids),
        known = known + ids.map { KnownCollection(it, automatically, newUntil = now + NEW_COLLECTION_PERIOD) }
            .associateBy { it.collectionId },
    )
}

/** The parent has seen these: never offered or switched on by themselves again. Changes nothing else. */
internal fun ChildSettings.markKnown(collectionIds: List<String>): ChildSettings =
    copy(known = known + collectionIds.filter { it !in known }.associateWith { KnownCollection(it) })

/** The parent moved this collection's own switch: known, and no longer "new" or "added automatically". */
internal fun ChildSettings.switchByParent(collectionId: String, allowed: Boolean): ChildSettings {
    val ids = profile.allowedCollectionIds
    return copy(
        profile = profile.copy(allowedCollectionIds = if (allowed) ids + collectionId else ids - collectionId),
        known = known + (collectionId to KnownCollection(collectionId)),
    )
}
