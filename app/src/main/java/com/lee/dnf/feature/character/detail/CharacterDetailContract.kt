package com.lee.dnf.feature.character.detail

import com.lee.dnf.core.base.UiIntent
import com.lee.dnf.core.base.UiSideEffect
import com.lee.dnf.core.base.UiState
import com.lee.dnf.domain.model.Character
import com.lee.dnf.domain.model.DundamInfo

class CharacterDetailContract {
    data class State(
        val isLoading: Boolean = false,
        val character: Character? = null,
        val dundamInfo: DundamInfo? = null,
        val errorMessage: String? = null
    ) : UiState

    sealed class Intent : UiIntent {
        data class LoadDetail(val serverId: String, val characterId: String) : Intent()
    }

    sealed class SideEffect : UiSideEffect {
        data class ShowToast(val message: String) : SideEffect()
    }
}
