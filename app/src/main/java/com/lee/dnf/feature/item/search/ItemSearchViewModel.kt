package com.lee.dnf.feature.item.search

import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ItemSearchViewModel @Inject constructor(
    private val repository: ItemRepository
) : BaseViewModel<ItemSearchContract.State, ItemSearchContract.Intent, ItemSearchContract.SideEffect>(
    ItemSearchContract.State()
) {

    override fun handleIntent(intent: ItemSearchContract.Intent) {
        when (intent) {
            is ItemSearchContract.Intent.UpdateQuery -> setState { copy(searchQuery = intent.query) }
            is ItemSearchContract.Intent.Search -> search()
            is ItemSearchContract.Intent.LoadMore -> { /* API가 next를 미지원하므로 현재는 추가 로직 없음 */ }
        }
    }

    private fun search() {
        val query = uiState.value.searchQuery
        if (query.isBlank()) return

        viewModelScope.launch {
            setState { copy(isLoading = true, items = emptyList()) }
            repository.searchItems(query)
                .onSuccess { list ->
                    setState { copy(isLoading = false, items = list, errorMessage = null) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }
}
