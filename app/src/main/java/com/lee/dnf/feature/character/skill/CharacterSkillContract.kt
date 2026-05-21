package com.lee.dnf.feature.character.skill

import com.lee.dnf.core.base.UiIntent
import com.lee.dnf.core.base.UiSideEffect
import com.lee.dnf.core.base.UiState
import com.lee.dnf.domain.model.SkillStyle

class CharacterSkillContract {
    data class State(
        val isLoading: Boolean = false,
        val skillStyle: SkillStyle? = null,
        val errorMessage: String? = null
    ) : UiState

    sealed class Intent : UiIntent {
        data class LoadSkills(val serverId: String, val characterId: String) : Intent()
    }

    sealed class SideEffect : UiSideEffect
}
