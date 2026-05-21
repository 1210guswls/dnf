package com.lee.dnf.feature.auction.sold

import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.AuctionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuctionSoldViewModel @Inject constructor(
    private val repository: AuctionRepository
) : BaseViewModel<AuctionSoldContract.State, AuctionSoldContract.Intent, AuctionSoldContract.SideEffect>(
    AuctionSoldContract.State()
) {

    override fun handleIntent(intent: AuctionSoldContract.Intent) {
        when (intent) {
            is AuctionSoldContract.Intent.UpdateQuery -> setState { copy(searchQuery = intent.query) }
            is AuctionSoldContract.Intent.Search -> search()
        }
    }

    private fun search() {
        val query = uiState.value.searchQuery
        if (query.isBlank()) return

        viewModelScope.launch {
            setState { copy(isLoading = true) }
            repository.searchAuctionSold(query)
                .onSuccess { list ->
                    setState { copy(isLoading = false, items = list, errorMessage = null) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }
}
