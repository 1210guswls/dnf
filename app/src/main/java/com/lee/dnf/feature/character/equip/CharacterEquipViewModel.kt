package com.lee.dnf.feature.character.equip

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.CharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterEquipViewModel @Inject constructor(
    private val repository: CharacterRepository,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<CharacterEquipContract.State, CharacterEquipContract.Intent, CharacterEquipContract.SideEffect>(
    CharacterEquipContract.State()
) {

    init {
        val serverId: String? = savedStateHandle["serverId"]
        val characterId: String? = savedStateHandle["characterId"]
        if (serverId != null && characterId != null) {
            dispatch(CharacterEquipContract.Intent.LoadEquip(serverId, characterId))
        }
    }

    override fun handleIntent(intent: CharacterEquipContract.Intent) {
        when (intent) {
            is CharacterEquipContract.Intent.LoadEquip -> loadEquip(intent.serverId, intent.characterId)
        }
    }

    private fun loadEquip(serverId: String, characterId: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            repository.getCharacterEquipment(serverId, characterId)
                .onSuccess { equipment ->
                    setState { copy(isLoading = false, equipment = equipment) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }
}
