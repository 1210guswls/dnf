package com.lee.dnf.feature.character.mist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.CharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterMistViewModel @Inject constructor(
    private val repository: CharacterRepository,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<CharacterMistContract.State, CharacterMistContract.Intent, CharacterMistContract.SideEffect>(
    CharacterMistContract.State()
) {

    init {
        val serverId: String? = savedStateHandle["serverId"]
        val characterId: String? = savedStateHandle["characterId"]
        if (serverId != null && characterId != null) {
            dispatch(CharacterMistContract.Intent.LoadMist(serverId, characterId))
        }
    }

    override fun handleIntent(intent: CharacterMistContract.Intent) {
        when (intent) {
            is CharacterMistContract.Intent.LoadMist -> loadMist(intent.serverId, intent.characterId)
        }
    }

    private fun loadMist(serverId: String, characterId: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            repository.getCharacterMist(serverId, characterId)
                .onSuccess { mist ->
                    setState { copy(isLoading = false, mist = mist) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }
}
