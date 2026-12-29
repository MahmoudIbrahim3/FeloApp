package com.mahmoud.feelo.core.domain.di

import com.mahmoud.feelo.core.domain.parent.CreateAdultChallengeUseCase
import com.mahmoud.feelo.core.domain.parent.ParentSession
import com.mahmoud.feelo.core.domain.parent.ResetPinUseCase
import com.mahmoud.feelo.core.domain.parent.UnlockWithPinUseCase
import com.mahmoud.feelo.core.domain.usecase.AddChildUseCase
import com.mahmoud.feelo.core.domain.usecase.AnswerNewCollectionsUseCase
import com.mahmoud.feelo.core.domain.usecase.ApplyNewCollectionsUseCase
import com.mahmoud.feelo.core.domain.usecase.ChangeAgeBandUseCase
import com.mahmoud.feelo.core.domain.usecase.CompleteOnboardingUseCase
import com.mahmoud.feelo.core.domain.usecase.ConnectBillingUseCase
import com.mahmoud.feelo.core.domain.usecase.CountCollectionVideosUseCase
import com.mahmoud.feelo.core.domain.usecase.GetCollectionUseCase
import com.mahmoud.feelo.core.domain.usecase.GetCollectionsForAgeUseCase
import com.mahmoud.feelo.core.domain.usecase.GetDailyQuotaUseCase
import com.mahmoud.feelo.core.domain.usecase.GetFavoritesUseCase
import com.mahmoud.feelo.core.domain.usecase.GetHomeFeedUseCase
import com.mahmoud.feelo.core.domain.usecase.GetResumePositionUseCase
import com.mahmoud.feelo.core.domain.usecase.GetUpNextUseCase
import com.mahmoud.feelo.core.domain.usecase.GetWeeklyActivityUseCase
import com.mahmoud.feelo.core.domain.usecase.GrantExtraVideosUseCase
import com.mahmoud.feelo.core.domain.usecase.HideVideoUseCase
import com.mahmoud.feelo.core.domain.usecase.MarkCollectionOpenedUseCase
import com.mahmoud.feelo.core.domain.usecase.ObserveAccessUseCase
import com.mahmoud.feelo.core.domain.usecase.ObserveNewCollectionsUseCase
import com.mahmoud.feelo.core.domain.usecase.RemoveVideoTodayUseCase
import com.mahmoud.feelo.core.domain.usecase.ReportVideoUseCase
import com.mahmoud.feelo.core.domain.usecase.SetAutoAddUseCase
import com.mahmoud.feelo.core.domain.usecase.StartWatchUseCase
import com.mahmoud.feelo.core.domain.usecase.PruneImageCacheUseCase
import com.mahmoud.feelo.core.domain.usecase.SyncCatalogUseCase
import com.mahmoud.feelo.core.domain.usecase.ToggleFavoriteUseCase
import com.mahmoud.feelo.core.domain.usecase.UpdateChildSettingsUseCase
import com.mahmoud.feelo.core.domain.usecase.UpdateWatchProgressUseCase
import kotlin.time.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.datetime.TimeZone
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

/**
 * Use cases are factories: each screen gets fresh instances, and the time zone is read again
 * whenever one is created (the device zone can change while travelling).
 */
val domainModule: Module = module {
    single<Clock> { Clock.System }
    factory<TimeZone> { TimeZone.currentSystemDefault() }

    factoryOf(::GetDailyQuotaUseCase)
    factoryOf(::GetHomeFeedUseCase)
    factoryOf(::GetUpNextUseCase)
    factoryOf(::StartWatchUseCase)
    factoryOf(::UpdateWatchProgressUseCase)
    factoryOf(::GrantExtraVideosUseCase)
    factoryOf(::RemoveVideoTodayUseCase)
    factoryOf(::HideVideoUseCase)
    factoryOf(::ToggleFavoriteUseCase)
    factoryOf(::GetCollectionUseCase)
    factoryOf(::GetFavoritesUseCase)
    factoryOf(::GetResumePositionUseCase)
    factoryOf(::ReportVideoUseCase)
    factoryOf(::SyncCatalogUseCase)
    factoryOf(::ApplyNewCollectionsUseCase)
    factoryOf(::ObserveNewCollectionsUseCase)
    factoryOf(::AnswerNewCollectionsUseCase)
    factoryOf(::SetAutoAddUseCase)
    factoryOf(::ChangeAgeBandUseCase)
    factoryOf(::MarkCollectionOpenedUseCase)
    factoryOf(::PruneImageCacheUseCase)

    // Onboarding and parent mode
    factoryOf(::GetCollectionsForAgeUseCase)
    factoryOf(::CountCollectionVideosUseCase)
    factoryOf(::AddChildUseCase)
    factoryOf(::CompleteOnboardingUseCase)
    factoryOf(::UpdateChildSettingsUseCase)
    factoryOf(::GetWeeklyActivityUseCase)

    // Subscriptions
    factoryOf(::ObserveAccessUseCase)
    factoryOf(::ConnectBillingUseCase)
    factory { UnlockWithPinUseCase(get(), get()) }
    factoryOf(::ResetPinUseCase)
    factory { CreateAdultChallengeUseCase() }
    // One session for the whole app: parent mode is open or not, wherever the parent is.
    single { ParentSession(get(), CoroutineScope(SupervisorJob() + Dispatchers.Default)) }
}
