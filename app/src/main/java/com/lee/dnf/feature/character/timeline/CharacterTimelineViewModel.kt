package com.lee.dnf.feature.character.timeline

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.CharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterTimelineViewModel @Inject constructor(
    private val repository: CharacterRepository,
    private val savedStateHandle: SavedStateHandle
) : BaseViewModel<CharacterTimelineContract.State, CharacterTimelineContract.Intent, CharacterTimelineContract.SideEffect>(
    CharacterTimelineContract.State()
) {

    private val serverId: String get() = savedStateHandle["serverId"] ?: ""
    private val characterId: String get() = savedStateHandle["characterId"] ?: ""

    init {
        dispatch(CharacterTimelineContract.Intent.LoadTimeline(serverId, characterId))
    }

    override fun handleIntent(intent: CharacterTimelineContract.Intent) {
        when (intent) {
            is CharacterTimelineContract.Intent.LoadTimeline -> loadTimeline()
            is CharacterTimelineContract.Intent.LoadMore -> loadMore()
        }
    }

    private fun loadTimeline() {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            repository.getCharacterTimeline(serverId, characterId)
                .onSuccess { timeline ->
                    setState { copy(isLoading = false, events = timeline.events, nextCursor = timeline.nextCursor) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }

    private fun loadMore() {
        val cursor = uiState.value.nextCursor ?: return
        if (uiState.value.isPaging) return

        viewModelScope.launch {
            setState { copy(isPaging = true) }
            repository.getCharacterTimeline(serverId, characterId, next = cursor)
                .onSuccess { timeline ->
                    setState { 
                        copy(
                            isPaging = false, 
                            events = events + timeline.events, 
                            nextCursor = timeline.nextCursor 
                        ) 
                    }
                }
                .onFailure { 
                    setState { copy(isPaging = false) }
                }
        }
    }
}
