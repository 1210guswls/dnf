package com.lee.dnf.feature.character.creature

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.CharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterCreatureViewModel @Inject constructor(
    private val repository: CharacterRepository,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<CharacterCreatureContract.State, CharacterCreatureContract.Intent, CharacterCreatureContract.SideEffect>(
    CharacterCreatureContract.State()
) {

    init {
        val serverId: String? = savedStateHandle["serverId"]
        val characterId: String? = savedStateHandle["characterId"]
        if (serverId != null && characterId != null) {
            dispatch(CharacterCreatureContract.Intent.LoadCreature(serverId, characterId))
        }
    }

    override fun handleIntent(intent: CharacterCreatureContract.Intent) {
        when (intent) {
            is CharacterCreatureContract.Intent.LoadCreature -> loadCreature(intent.serverId, intent.characterId)
        }
    }

    private fun loadCreature(serverId: String, characterId: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            repository.getCharacterCreature(serverId, characterId)
                .onSuccess { creature ->
                    setState { copy(isLoading = false, creature = creature) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }
}
