package com.lee.dnf.feature.character.avatar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.CharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterAvatarViewModel @Inject constructor(
    private val repository: CharacterRepository,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<CharacterAvatarContract.State, CharacterAvatarContract.Intent, CharacterAvatarContract.SideEffect>(
    CharacterAvatarContract.State()
) {

    init {
        val serverId: String? = savedStateHandle["serverId"]
        val characterId: String? = savedStateHandle["characterId"]
        if (serverId != null && characterId != null) {
            dispatch(CharacterAvatarContract.Intent.LoadAvatar(serverId, characterId))
        }
    }

    override fun handleIntent(intent: CharacterAvatarContract.Intent) {
        when (intent) {
            is CharacterAvatarContract.Intent.LoadAvatar -> loadAvatar(intent.serverId, intent.characterId)
        }
    }

    private fun loadAvatar(serverId: String, characterId: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            repository.getCharacterAvatar(serverId, characterId)
                .onSuccess { list ->
                    setState { copy(isLoading = false, avatars = list) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }
}
