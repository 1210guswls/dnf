package com.lee.dnf.feature.character.status

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.CharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterStatusViewModel @Inject constructor(
    private val repository: CharacterRepository,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<CharacterStatusContract.State, CharacterStatusContract.Intent, CharacterStatusContract.SideEffect>(
    CharacterStatusContract.State()
) {

    init {
        val serverId: String? = savedStateHandle["serverId"]
        val characterId: String? = savedStateHandle["characterId"]
        if (serverId != null && characterId != null) {
            dispatch(CharacterStatusContract.Intent.LoadStatus(serverId, characterId))
        }
    }

    override fun handleIntent(intent: CharacterStatusContract.Intent) {
        when (intent) {
            is CharacterStatusContract.Intent.LoadStatus -> loadStatus(intent.serverId, intent.characterId)
        }
    }

    private fun loadStatus(serverId: String, characterId: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            repository.getCharacterStatus(serverId, characterId)
                .onSuccess { status ->
                    setState { copy(isLoading = false, status = status) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }
}
