package com.mahmoud.feelo.di

import com.mahmoud.feelo.core.billing.di.noStoreBillingModule
import com.mahmoud.feelo.core.billing.fake.NoStoreBillingRepository
import com.mahmoud.feelo.core.data.catalog.CatalogRemoteDataSource
import com.mahmoud.feelo.core.data.catalog.FakeCatalogDataSource
import com.mahmoud.feelo.core.data.di.DataConfig
import com.mahmoud.feelo.core.data.di.inMemoryPlatformDataModule
import com.mahmoud.feelo.core.domain.parent.CreateAdultChallengeUseCase
import com.mahmoud.feelo.core.domain.parent.ParentSession
import com.mahmoud.feelo.core.domain.parent.ResetPinUseCase
import com.mahmoud.feelo.core.domain.parent.UnlockWithPinUseCase
import com.mahmoud.feelo.core.domain.repository.BillingRepository
import com.mahmoud.feelo.core.domain.repository.EntitlementCache
import com.mahmoud.feelo.core.domain.repository.CatalogRepository
import com.mahmoud.feelo.core.domain.repository.FavoritesRepository
import com.mahmoud.feelo.core.domain.repository.HiddenVideosRepository
import com.mahmoud.feelo.core.domain.repository.IdGenerator
import com.mahmoud.feelo.core.domain.repository.NetworkMonitor
import com.mahmoud.feelo.core.domain.repository.ProfileRepository
import com.mahmoud.feelo.core.domain.repository.SettingsRepository
import com.mahmoud.feelo.core.domain.repository.VideoReporter
import com.mahmoud.feelo.core.domain.repository.WatchHistoryRepository
import com.mahmoud.feelo.core.domain.usecase.AddChildUseCase
import com.mahmoud.feelo.core.domain.usecase.AnswerNewCollectionsUseCase
import com.mahmoud.feelo.core.domain.usecase.ApplyNewCollectionsUseCase
import com.mahmoud.feelo.core.domain.usecase.ChangeAgeBandUseCase
import com.mahmoud.feelo.core.domain.usecase.CompleteOnboardingUseCase
import com.mahmoud.feelo.core.domain.usecase.ConnectBillingUseCase
import com.mahmoud.feelo.core.domain.usecase.GetCollectionUseCase
import com.mahmoud.feelo.core.domain.usecase.GetCollectionsForAgeUseCase
import com.mahmoud.feelo.core.domain.usecase.GetDailyQuotaUseCase
import com.mahmoud.feelo.core.domain.usecase.GetFavoritesUseCase
import com.mahmoud.feelo.core.domain.usecase.GetHomeFeedUseCase
import com.mahmoud.feelo.core.domain.usecase.GetResumePositionUseCase
import com.mahmoud.feelo.core.domain.usecase.GetUpNextUseCase
import com.mahmoud.feelo.core.domain.usecase.GetWeeklyActivityUseCase
import com.mahmoud.feelo.core.domain.usecase.GrantExtraVideosUseCase
import com.mahmoud.feelo.core.domain.usecase.MarkCollectionOpenedUseCase
import com.mahmoud.feelo.core.domain.usecase.ObserveNewCollectionsUseCase
import com.mahmoud.feelo.core.domain.usecase.RemoveVideoTodayUseCase
import com.mahmoud.feelo.core.domain.usecase.HideVideoUseCase
import com.mahmoud.feelo.core.domain.usecase.ObserveAccessUseCase
import com.mahmoud.feelo.core.domain.usecase.ReportVideoUseCase
import com.mahmoud.feelo.core.domain.usecase.SetAutoAddUseCase
import com.mahmoud.feelo.core.domain.usecase.StartWatchUseCase
import com.mahmoud.feelo.core.domain.usecase.PruneImageCacheUseCase
import com.mahmoud.feelo.core.domain.usecase.SyncCatalogUseCase
import com.mahmoud.feelo.core.domain.usecase.ToggleFavoriteUseCase
import com.mahmoud.feelo.core.domain.usecase.UpdateChildSettingsUseCase
import com.mahmoud.feelo.core.domain.usecase.UpdateWatchProgressUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication

class KoinGraphTest {

    /**
     * The real graph with platform storage swapped for in-memory storage and billing without a
     * store (no Android Context in host tests, never RevenueCat).
     */
    private fun withGraph(block: KoinApplication.() -> Unit) {
        val app = koinApplication {
            allowOverride(true)
            modules(appModules + inMemoryPlatformDataModule() + noStoreBillingModule())
        }
        try {
            app.block()
        } finally {
            app.close()
        }
    }

    @Test
    fun everyGradleModuleContributesOneKoinModule() {
        // designsystem, domain, data, player, billing, onboarding, child, parent
        assertEquals(8, appModules.size)
        assertEquals(appModules.size, appModules.toSet().size)
    }

    @Test
    fun graphLoads() = withGraph {
        // Resolving every definition catches missing bindings.
        koin.getAll<Any>()
    }

    @Test
    fun repositoriesAndUseCasesResolve() = withGraph {
        listOf(
            koin.get<CatalogRepository>(),
            koin.get<ProfileRepository>(),
            koin.get<WatchHistoryRepository>(),
            koin.get<FavoritesRepository>(),
            koin.get<HiddenVideosRepository>(),
            koin.get<SettingsRepository>(),
            koin.get<VideoReporter>(),
            koin.get<IdGenerator>(),
            koin.get<GetHomeFeedUseCase>(),
            koin.get<GetDailyQuotaUseCase>(),
            koin.get<StartWatchUseCase>(),
            koin.get<GetUpNextUseCase>(),
            koin.get<UpdateWatchProgressUseCase>(),
            koin.get<GrantExtraVideosUseCase>(),
            koin.get<RemoveVideoTodayUseCase>(),
            koin.get<HideVideoUseCase>(),
            koin.get<ToggleFavoriteUseCase>(),
            koin.get<SyncCatalogUseCase>(),
            koin.get<PruneImageCacheUseCase>(),
            // Phase 2 (child screens) and Phase 3 (onboarding, gate, parent mode).
            koin.get<GetCollectionUseCase>(),
            koin.get<GetFavoritesUseCase>(),
            koin.get<GetCollectionsForAgeUseCase>(),
            koin.get<AddChildUseCase>(),
            koin.get<CompleteOnboardingUseCase>(),
            koin.get<UpdateChildSettingsUseCase>(),
            koin.get<GetWeeklyActivityUseCase>(),
            koin.get<UnlockWithPinUseCase>(),
            koin.get<ResetPinUseCase>(),
            koin.get<CreateAdultChallengeUseCase>(),
            // Phase 4 (player).
            koin.get<GetResumePositionUseCase>(),
            koin.get<ReportVideoUseCase>(),
            koin.get<NetworkMonitor>(),
            koin.get<ParentSession>(),
            // Phase 6 (subscriptions).
            koin.get<BillingRepository>(),
            koin.get<ObserveAccessUseCase>(),
            // Phase 8 (parent consent, entitlement cache).
            koin.get<ConnectBillingUseCase>(),
            koin.get<EntitlementCache>(),
            // New collections for existing children.
            koin.get<ApplyNewCollectionsUseCase>(),
            koin.get<ObserveNewCollectionsUseCase>(),
            koin.get<AnswerNewCollectionsUseCase>(),
            koin.get<SetAutoAddUseCase>(),
            koin.get<ChangeAgeBandUseCase>(),
            koin.get<MarkCollectionOpenedUseCase>(),
        ).forEach { assertTrue(it !is Unit) }
    }

    @Test
    fun testsNeverConfigureRevenueCat() = withGraph {
        assertIs<NoStoreBillingRepository>(koin.get<BillingRepository>())
    }

    @Test
    fun testsAndPreviewsUseTheFakeCatalog_neverTheNetwork() = withGraph {
        assertTrue(koin.get<DataConfig>().useFakeCatalog)
        assertIs<FakeCatalogDataSource>(koin.get<CatalogRemoteDataSource>())
    }
}
