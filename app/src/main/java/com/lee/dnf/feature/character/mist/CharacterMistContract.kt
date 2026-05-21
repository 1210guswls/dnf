package com.lee.dnf.feature.character.mist

import com.lee.dnf.core.base.UiIntent
import com.lee.dnf.core.base.UiSideEffect
import com.lee.dnf.core.base.UiState
import com.lee.dnf.domain.model.MistAssimilation

class CharacterMistContract {
    data class State(
        val isLoading: Boolean = false,
        val mist: MistAssimilation? = null,
        val errorMessage: String? = null
    ) : UiState

    sealed class Intent : UiIntent {
        data class LoadMist(val serverId: String, val characterId: String) : Intent()
    }

    sealed class SideEffect : UiSideEffect {
        data class ShowToast(val message: String) : SideEffect()
    }
}
