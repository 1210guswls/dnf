package com.lee.dnf.feature.character.search

import com.lee.dnf.core.base.UiIntent
import com.lee.dnf.core.base.UiSideEffect
import com.lee.dnf.core.base.UiState
import com.lee.dnf.domain.model.Character
import com.lee.dnf.domain.model.Server

class CharacterContract {
    data class State(
        val isLoading: Boolean = false,
        val isRefreshingDundam: Boolean = false,
        val refreshProgress: Int = 0,
        val refreshTotal: Int = 0,
        val currentlyRefreshingId: String? = null,
        val servers: List<Server> = emptyList(),
        val selectedServer: Server? = null,
        val searchQuery: String = "",
        val characters: List<Character> = emptyList(),
        val recentCharacters: List<Character> = emptyList(),
        val sortOrder: SortOrder = SortOrder.RECENT,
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
        object RefreshAllDundam : Intent()
        data class ChangeSortOrder(val sortOrder: SortOrder) : Intent()
    }

    enum class SortOrder(val label: String) {
        RECENT("최근 검색순"),
        DAMAGE("던담 딜순"),
        FAME("명성순")
    }

    sealed class SideEffect : UiSideEffect {
        data class NavigateToDetail(val serverId: String, val characterId: String) : SideEffect()
    }
}
