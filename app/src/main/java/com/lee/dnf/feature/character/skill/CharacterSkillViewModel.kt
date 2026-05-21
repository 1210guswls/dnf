package com.lee.dnf.feature.character.skill

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.CharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterSkillViewModel @Inject constructor(
    private val repository: CharacterRepository,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<CharacterSkillContract.State, CharacterSkillContract.Intent, CharacterSkillContract.SideEffect>(
    CharacterSkillContract.State()
) {

    init {
        val serverId: String? = savedStateHandle["serverId"]
        val characterId: String? = savedStateHandle["characterId"]
        if (serverId != null && characterId != null) {
            dispatch(CharacterSkillContract.Intent.LoadSkills(serverId, characterId))
        }
    }

    override fun handleIntent(intent: CharacterSkillContract.Intent) {
        when (intent) {
            is CharacterSkillContract.Intent.LoadSkills -> loadSkills(intent.serverId, intent.characterId)
        }
    }

    private fun loadSkills(serverId: String, characterId: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            repository.getCharacterSkillStyle(serverId, characterId)
                .onSuccess { style ->
                    setState { copy(isLoading = false, skillStyle = style) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }
}
