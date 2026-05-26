package com.lee.dnf.feature.character.detail

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.CharacterRepository
import com.lee.dnf.domain.model.DundamInfo
import com.lee.dnf.feature.character.dundam.DundamFetcher
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterDetailViewModel @Inject constructor(
    private val repository: CharacterRepository,
    savedStateHandle: SavedStateHandle,
    @ApplicationContext context: Context
) : BaseViewModel<CharacterDetailContract.State, CharacterDetailContract.Intent, CharacterDetailContract.SideEffect>(
    CharacterDetailContract.State()
) {

    private val dundamFetcher = DundamFetcher(context)

    init {
        val serverId: String? = savedStateHandle["serverId"]
        val characterId: String? = savedStateHandle["characterId"]
        
        if (serverId != null && characterId != null) {
            dispatch(CharacterDetailContract.Intent.LoadDetail(serverId, characterId))
            fetchDundamInfo(serverId, characterId)
        }

        // 던담 정보 실시간 구독
        viewModelScope.launch {
            dundamFetcher.dundamInfo.collect { info ->
                if (info != null) {
                    setState { copy(dundamInfo = info) }
                    // 검색 이력에도 던담 수치 업데이트
                    updateCharacterWithDundam(info)
                }
            }
        }
    }

    private fun updateCharacterWithDundam(info: DundamInfo) {
        val currentChar = uiState.value.character ?: return
        viewModelScope.launch {
            val updatedChar = currentChar.copy(
                dundamDamage = info.damage,
                dundamRank = info.ranking
            )
            repository.saveRecentCharacter(updatedChar)
        }
    }

    private fun fetchDundamInfo(serverId: String, characterId: String) {
        dundamFetcher.fetch(serverId, characterId)
    }

    override fun handleIntent(intent: CharacterDetailContract.Intent) {
        when (intent) {
            is CharacterDetailContract.Intent.LoadDetail -> loadDetail(intent.serverId, intent.characterId)
        }
    }

    private fun loadDetail(serverId: String, characterId: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            repository.getCharacterBaseInfo(serverId, characterId)
                .onSuccess { character ->
                    setState { copy(isLoading = false, character = character) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }
}
