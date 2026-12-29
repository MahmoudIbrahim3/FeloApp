package com.mahmoud.feelo.core.domain.usecase

import com.mahmoud.feelo.core.domain.repository.CatalogRepository
import kotlinx.coroutines.CancellationException
import kotlin.time.Clock

sealed interface CatalogSync {
    data object Synced : CatalogSync

    /** Fetch failed (e.g. offline). The app keeps working from the cache. */
    data class Failed(val cause: Throwable) : CatalogSync
}

/**
 * Syncs the cached catalog with the backend. Runs on every app start: only changed rows are
 * downloaded, so it is cheap. Then each child gets or is offered the collections that are new
 * for them ([ApplyNewCollectionsUseCase]). The app start waits for it only when nothing is cached yet.
 */
class SyncCatalogUseCase(
    private val catalog: CatalogRepository,
    private val clock: Clock,
    private val applyNewCollections: ApplyNewCollectionsUseCase,
) {
    suspend operator fun invoke(): CatalogSync = try {
        catalog.refresh(clock.now())
        // Only after a successful refresh. If the app stops in between, the next sync catches up.
        applyNewCollections()
        CatalogSync.Synced
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        CatalogSync.Failed(e)
    }
}
