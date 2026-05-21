package com.lee.dnf.feature.character.buff

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.JobRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterBuffViewModel @Inject constructor(
    private val repository: JobRepository,
    private val savedStateHandle: SavedStateHandle
) : BaseViewModel<CharacterBuffContract.State, CharacterBuffContract.Intent, CharacterBuffContract.SideEffect>(
    CharacterBuffContract.State()
) {

    private val serverId: String get() = savedStateHandle["serverId"] ?: ""
    private val characterId: String get() = savedStateHandle["characterId"] ?: ""

    init {
        dispatch(CharacterBuffContract.Intent.LoadBuffInfo(serverId, characterId))
    }

    override fun handleIntent(intent: CharacterBuffContract.Intent) {
        when (intent) {
            is CharacterBuffContract.Intent.LoadBuffInfo -> loadBuffInfo()
        }
    }

    private fun loadBuffInfo() {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            
            val equipDeferred = async { repository.getCharacterBuffEquip(serverId, characterId) }
            val avatarDeferred = async { repository.getCharacterBuffAvatar(serverId, characterId) }
            val creatureDeferred = async { repository.getCharacterBuffCreature(serverId, characterId) }

            val equipRes = equipDeferred.await()
            val avatarRes = avatarDeferred.await()
            val creatureRes = creatureDeferred.await()

            setState {
                copy(
                    isLoading = false,
                    buffEquip = equipRes.getOrNull(),
                    buffAvatar = avatarRes.getOrNull(),
                    buffCreature = creatureRes.getOrNull()
                )
            }
        }
    }
}
