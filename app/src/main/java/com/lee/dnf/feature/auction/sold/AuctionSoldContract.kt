package com.lee.dnf.feature.auction.sold

import com.lee.dnf.core.base.UiIntent
import com.lee.dnf.core.base.UiSideEffect
import com.lee.dnf.core.base.UiState
import com.lee.dnf.domain.model.AuctionSold

class AuctionSoldContract {
    data class State(
        val isLoading: Boolean = false,
        val searchQuery: String = "",
        val items: List<AuctionSold> = emptyList(),
        val errorMessage: String? = null
    ) : UiState

    sealed class Intent : UiIntent {
        data class UpdateQuery(val query: String) : Intent()
        object Search : Intent()
    }

    sealed class SideEffect : UiSideEffect {
        data class ShowToast(val message: String) : SideEffect()
    }
}
