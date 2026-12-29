package com.mahmoud.feelo.core.domain.usecase

import com.mahmoud.feelo.core.domain.catalog.OfferedCatalog
import com.mahmoud.feelo.core.domain.catalog.addNew
import com.mahmoud.feelo.core.domain.catalog.markKnown
import com.mahmoud.feelo.core.domain.repository.CatalogRepository
import com.mahmoud.feelo.core.domain.repository.HiddenVideosRepository
import com.mahmoud.feelo.core.domain.repository.ProfileRepository
import com.mahmoud.feelo.core.model.AgeBand
import com.mahmoud.feelo.core.model.Collection
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/**
 * After a successful sync, for every child (also those the free plan keeps locked): switches on
 * what is new when auto-add is on, and leaves it for the parent when it is off. Each child is
 * saved in one transaction, and running it again changes nothing.
 */
class ApplyNewCollectionsUseCase(
    private val catalog: CatalogRepository,
    private val profiles: ProfileRepository,
    private val hidden: HiddenVideosRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke() {
        profiles.observeProfiles().first().forEach { child ->
            val offered = OfferedCatalog.read(catalog, hidden, child.id)
            profiles.edit(child.id) { offered.applyTo(it, clock.now()) }
        }
    }
}

/** What the dashboard and the dot on the child's parents button show about new collections. */
data class NewCollectionsStatus(
    /** New collections waiting for the parent, in catalog order. Always empty while auto-add is on. */
    val waiting: List<Collection> = emptyList(),
    /** Some of [waiting] may be old ones this parent switched off before v6: use neutral wording. */
    val neutral: Boolean = false,
    /** Switched on by auto-add in the last 7 days. */
    val autoAddedIds: Set<String> = emptySet(),
)

class ObserveNewCollectionsUseCase(
    private val catalog: CatalogRepository,
    private val profiles: ProfileRepository,
    private val hidden: HiddenVideosRepository,
    private val clock: Clock,
) {
    operator fun invoke(childId: String): Flow<NewCollectionsStatus> = combine(
        profiles.observeSettings(childId).filterNotNull(),
        catalog.observeCollections(),
        catalog.observeVideos(),
        hidden.observeHiddenIds(childId),
    ) { child, collections, videos, hiddenIds ->
        val now = clock.now()
        NewCollectionsStatus(
            waiting = if (child.profile.autoAddNewCollections) {
                emptyList()
            } else {
                OfferedCatalog(collections, videos, hiddenIds).newFor(child)
            },
            neutral = child.profile.neutralNewCard,
            autoAddedIds = child.known.values
                .filter { it.autoAdded && it.isRecentlyAdded(now) }
                .mapTo(HashSet()) { it.collectionId },
        )
    }.distinctUntilChanged()
}

/** The three buttons of the dashboard's new-collections card. The ids are the ones the card showed. */
class AnswerNewCollectionsUseCase(
    private val catalog: CatalogRepository,
    private val profiles: ProfileRepository,
    private val hidden: HiddenVideosRepository,
    private val clock: Clock,
) {
    /** "ضيفهم": switches these on, nothing else. */
    suspend fun add(childId: String, collectionIds: List<String>) {
        profiles.edit(childId) { child ->
            child.addNew(collectionIds, automatically = false, now = clock.now())
                .let { it.copy(profile = it.profile.copy(neutralNewCard = false)) }
        }
    }

    /** "ضيف الجديد دايمًا": switches these on and turns auto-add on. */
    suspend fun addAlways(childId: String, collectionIds: List<String>) {
        val offered = OfferedCatalog.read(catalog, hidden, childId)
        profiles.edit(childId) { child ->
            val now = clock.now()
            offered.turnOnAutoAdd(child.addNew(collectionIds, automatically = false, now = now), now)
        }
    }

    /** "مش دلوقتي": the parent has seen these; none is switched on. */
    suspend fun notNow(childId: String, collectionIds: List<String>) {
        profiles.edit(childId) { child ->
            child.markKnown(collectionIds)
                .let { it.copy(profile = it.profile.copy(neutralNewCard = false)) }
        }
    }
}

/** The auto-add setting. On also switches on what is new right now; off switches nothing off. */
class SetAutoAddUseCase(
    private val catalog: CatalogRepository,
    private val profiles: ProfileRepository,
    private val hidden: HiddenVideosRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(childId: String, on: Boolean) {
        val offered = OfferedCatalog.read(catalog, hidden, childId)
        profiles.edit(childId) { child ->
            if (on) {
                offered.turnOnAutoAdd(child, clock.now())
            } else {
                child.copy(profile = child.profile.copy(autoAddNewCollections = false))
            }
        }
    }
}

/**
 * Moves a child to another age band and applies the new-collections rules to it at once. No
 * screen offers this yet; an age control must go through here.
 */
class ChangeAgeBandUseCase(
    private val catalog: CatalogRepository,
    private val profiles: ProfileRepository,
    private val hidden: HiddenVideosRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(childId: String, ageBand: AgeBand) {
        val offered = OfferedCatalog.read(catalog, hidden, childId)
        profiles.edit(childId) { child ->
            if (child.profile.ageBand == ageBand) {
                child
            } else {
                offered.applyTo(child.copy(profile = child.profile.copy(ageBand = ageBand)), clock.now())
            }
        }
    }
}

/** The child opened a collection: its "جديد" badge goes away. */
class MarkCollectionOpenedUseCase(private val profiles: ProfileRepository) {
    suspend operator fun invoke(childId: String, collectionId: String) {
        profiles.edit(childId) { child ->
            val row = child.known[collectionId]
            if (row?.newUntil == null || row.opened) {
                child
            } else {
                child.copy(known = child.known + (collectionId to row.copy(opened = true)))
            }
        }
    }
}
