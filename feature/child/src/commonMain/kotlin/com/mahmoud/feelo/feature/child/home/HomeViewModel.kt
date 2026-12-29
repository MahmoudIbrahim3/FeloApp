package com.mahmoud.feelo.feature.child.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahmoud.feelo.core.domain.usecase.ContinueWatching
import com.mahmoud.feelo.core.domain.usecase.GetDailyQuotaUseCase
import com.mahmoud.feelo.core.domain.usecase.GetHomeFeedUseCase
import com.mahmoud.feelo.core.domain.usecase.HomeFeed
import com.mahmoud.feelo.core.domain.usecase.ObserveNewCollectionsUseCase
import com.mahmoud.feelo.core.domain.usecase.Shelf
import com.mahmoud.feelo.core.model.Collection
import com.mahmoud.feelo.core.model.DailyQuota
import com.mahmoud.feelo.core.model.Video
import com.mahmoud.feelo.core.model.WatchSource
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Content(
        val childName: String,
        val avatarColor: Long,
        val quota: DailyQuota,
        val continueWatching: ContinueWatching?,
        /** The covers row: newly added first, then catalog order. */
        val collections: List<Collection>,
        val newToday: List<Video>,
        /** One section per collection: its next videos, none repeated from above. */
        val shelves: List<Shelf>,
        /** Collections with a "جديد" badge. */
        val newCollectionIds: Set<String> = emptySet(),
        /** New collections wait for the parent: a small dot on the parents button. */
        val parentHasNews: Boolean = false,
    ) : HomeUiState {
        /** Nothing is visible to this child right now: show the empty state instead of rails. */
        val isEmpty: Boolean get() = newToday.isEmpty() && continueWatching == null && shelves.isEmpty()
    }
}

sealed interface HomeEvent {
    /** The child came to Home, from another screen or back to the app. New collections move to the front. */
    data object Entered : HomeEvent
    data class VideoClicked(val youtubeId: String, val source: WatchSource) : HomeEvent
    data class CollectionClicked(val collectionId: String) : HomeEvent
    data object LockClicked : HomeEvent
}

sealed interface HomeEffect {
    data class OpenVideo(val youtubeId: String, val source: WatchSource) : HomeEffect
    data class OpenCollection(val collectionId: String) : HomeEffect
    data object OpenGate : HomeEffect
}

class HomeViewModel(
    private val childId: String,
    private val getHomeFeed: GetHomeFeedUseCase,
    private val getQuota: GetDailyQuotaUseCase,
    private val observeNewCollections: ObserveNewCollectionsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private val entries = MutableStateFlow(0)

    private val effectChannel = Channel<HomeEffect>(Channel.BUFFERED)
    val effects: Flow<HomeEffect> = effectChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            combine(getHomeFeed(childId, entries), getQuota(childId), observeNewCollections(childId)) { feed, quota, new ->
                toContent(feed, quota, parentHasNews = new.waiting.isNotEmpty())
            }.collect { _state.value = it }
        }
    }

    fun onEvent(event: HomeEvent) {
        val effect = when (event) {
            HomeEvent.Entered -> {
                entries.update { it + 1 }
                return
            }
            is HomeEvent.VideoClicked -> HomeEffect.OpenVideo(event.youtubeId, event.source)
            is HomeEvent.CollectionClicked -> HomeEffect.OpenCollection(event.collectionId)
            HomeEvent.LockClicked -> HomeEffect.OpenGate
        }
        effectChannel.trySend(effect)
    }

    companion object {
        internal fun toContent(feed: HomeFeed, quota: DailyQuota, parentHasNews: Boolean) = HomeUiState.Content(
            childName = feed.child.nickname,
            avatarColor = feed.child.avatarColor,
            quota = quota,
            continueWatching = feed.continueWatching,
            collections = feed.collections,
            newToday = feed.newToday,
            shelves = feed.shelves,
            newCollectionIds = feed.newCollectionIds,
            parentHasNews = parentHasNews,
        )
    }
}
