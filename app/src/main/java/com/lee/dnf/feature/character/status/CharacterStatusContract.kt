package com.lee.dnf.feature.character.status

import com.lee.dnf.core.base.UiIntent
import com.lee.dnf.core.base.UiSideEffect
import com.lee.dnf.core.base.UiState
import com.lee.dnf.domain.model.CharacterStatus

class CharacterStatusContract {
    data class State(
        val isLoading: Boolean = false,
        val status: CharacterStatus? = null,
        val errorMessage: String? = null
    ) : UiState

    sealed class Intent : UiIntent {
        data class LoadStatus(val serverId: String, val characterId: String) : Intent()
    }

    sealed class SideEffect : UiSideEffect {
        data class ShowToast(val message: String) : SideEffect()
    }
}
