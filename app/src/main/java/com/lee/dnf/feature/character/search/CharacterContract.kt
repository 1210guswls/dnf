package com.lee.dnf.feature.character.search

import com.lee.dnf.core.base.UiIntent
import com.lee.dnf.core.base.UiSideEffect
import com.lee.dnf.core.base.UiState
import com.lee.dnf.domain.model.Character
import com.lee.dnf.domain.model.Server

class CharacterContract {
    data class State(
        val isLoading: Boolean = false,
        val servers: List<Server> = emptyList(),
        val selectedServer: Server? = null,
        val searchQuery: String = "",
        val characters: List<Character> = emptyList(),
        val recentCharacters: List<Character> = emptyList(),
        val errorMessage: String? = null
    ) : UiState

    sealed class Intent : UiIntent {
        object LoadInitialData : Intent()
        data class SelectServer(val server: Server) : Intent()
        data class UpdateSearchQuery(val query: String) : Intent()
        object Search : Intent()
        data class ClickCharacter(val character: Character) : Intent()
        data class DeleteRecent(val characterId: String) : Intent()
        data class ReorderRecent(val fromIndex: Int, val toIndex: Int) : Intent()
    }

    sealed class SideEffect : UiSideEffect {
        data class NavigateToDetail(val serverId: String, val characterId: String) : SideEffect()
    }
}
