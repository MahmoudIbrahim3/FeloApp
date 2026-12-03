package com.mahmoud.feelo.core.domain.usecase

import com.mahmoud.feelo.core.domain.repository.CatalogRepository
import com.mahmoud.feelo.core.model.AgeBand
import com.mahmoud.feelo.core.model.Video
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * How many videos each collection has for an age band ("48 فيديو" on the dashboard), by
 * collection id. Counts the videos a child of that band could watch (embeddable, made for kids,
 * the band in the video's own bands), whether the collection is allowed or not. Videos a parent
 * hid for one child are still counted.
 */
class CountCollectionVideosUseCase(private val catalog: CatalogRepository) {
    operator fun invoke(ageBand: AgeBand): Flow<Map<String, Int>> =
        catalog.observeVideos().map { videos -> countFor(videos, ageBand) }

    companion object {
        fun countFor(videos: List<Video>, ageBand: AgeBand): Map<String, Int> =
            videos
                .filter { ageBand in it.ageBands && it.embeddable && it.madeForKids }
                .groupingBy { it.collectionId }
                .eachCount()
    }
}
