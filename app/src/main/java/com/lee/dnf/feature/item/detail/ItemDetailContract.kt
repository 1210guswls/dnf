package com.lee.dnf.feature.item.detail

import com.lee.dnf.core.base.UiIntent
import com.lee.dnf.core.base.UiSideEffect
import com.lee.dnf.core.base.UiState
import com.lee.dnf.domain.model.ItemDetail

class ItemDetailContract {
    data class State(
        val isLoading: Boolean = false,
        val item: ItemDetail? = null,
        val errorMessage: String? = null
    ) : UiState

    sealed class Intent : UiIntent {
        data class LoadDetail(val itemId: String) : Intent()
    }

    sealed class SideEffect : UiSideEffect
}
