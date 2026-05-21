package com.lee.dnf.feature.item.set_search

import com.lee.dnf.core.base.UiIntent
import com.lee.dnf.core.base.UiSideEffect
import com.lee.dnf.core.base.UiState
import com.lee.dnf.domain.model.SetItem

class SetItemSearchContract {
    data class State(
        val isLoading: Boolean = false,
        val searchQuery: String = "",
        val items: List<SetItem> = emptyList(),
        val errorMessage: String? = null
    ) : UiState

    sealed class Intent : UiIntent {
        data class UpdateQuery(val query: String) : Intent()
        object Search : Intent()
    }

    sealed class SideEffect : UiSideEffect
}
