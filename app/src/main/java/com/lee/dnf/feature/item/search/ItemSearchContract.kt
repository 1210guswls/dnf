package com.lee.dnf.feature.item.search

import com.lee.dnf.core.base.UiIntent
import com.lee.dnf.core.base.UiSideEffect
import com.lee.dnf.core.base.UiState
import com.lee.dnf.domain.model.Item

class ItemSearchContract {
    data class State(
        val isLoading: Boolean = false,
        val isPaging: Boolean = false,
        val searchQuery: String = "",
        val items: List<Item> = emptyList(),
        val errorMessage: String? = null
    ) : UiState

    sealed class Intent : UiIntent {
        data class UpdateQuery(val query: String) : Intent()
        object Search : Intent()
        object LoadMore : Intent()
    }

    sealed class SideEffect : UiSideEffect {
        data class ShowToast(val message: String) : SideEffect()
    }
}
