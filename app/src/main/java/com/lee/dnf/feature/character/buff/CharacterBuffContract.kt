package com.lee.dnf.feature.character.buff

import com.lee.dnf.core.base.UiIntent
import com.lee.dnf.core.base.UiSideEffect
import com.lee.dnf.core.base.UiState
import com.lee.dnf.domain.model.BuffAvatar
import com.lee.dnf.domain.model.BuffCreature
import com.lee.dnf.domain.model.BuffEquip

class CharacterBuffContract {
    data class State(
        val isLoading: Boolean = false,
        val buffEquip: BuffEquip? = null,
        val buffAvatar: BuffAvatar? = null,
        val buffCreature: BuffCreature? = null,
        val errorMessage: String? = null
    ) : UiState

    sealed class Intent : UiIntent {
        data class LoadBuffInfo(val serverId: String, val characterId: String) : Intent()
    }

    sealed class SideEffect : UiSideEffect
}
