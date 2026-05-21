package com.lee.dnf.feature.item.set_detail

import com.lee.dnf.core.base.UiIntent
import com.lee.dnf.core.base.UiSideEffect
import com.lee.dnf.core.base.UiState
import com.lee.dnf.domain.model.SetItemDetail

class SetItemDetailContract {
    data class State(
        val isLoading: Boolean = false,
        val item: SetItemDetail? = null,
        val errorMessage: String? = null
    ) : UiState

    sealed class Intent : UiIntent {
        data class LoadDetail(val setItemId: String) : Intent()
    }

    sealed class SideEffect : UiSideEffect
}
