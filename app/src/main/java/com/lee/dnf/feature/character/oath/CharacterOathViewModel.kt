package com.lee.dnf.feature.character.oath

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.CharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterOathViewModel @Inject constructor(
    private val repository: CharacterRepository,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<CharacterOathContract.State, CharacterOathContract.Intent, CharacterOathContract.SideEffect>(
    CharacterOathContract.State()
) {

    init {
        val serverId: String? = savedStateHandle["serverId"]
        val characterId: String? = savedStateHandle["characterId"]
        if (serverId != null && characterId != null) {
            dispatch(CharacterOathContract.Intent.LoadOath(serverId, characterId))
        }
    }

    override fun handleIntent(intent: CharacterOathContract.Intent) {
        when (intent) {
            is CharacterOathContract.Intent.LoadOath -> loadOath(intent.serverId, intent.characterId)
        }
    }

    private fun loadOath(serverId: String, characterId: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            repository.getCharacterOath(serverId, characterId)
                .onSuccess { oath ->
                    setState { copy(isLoading = false, oath = oath) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }
}
