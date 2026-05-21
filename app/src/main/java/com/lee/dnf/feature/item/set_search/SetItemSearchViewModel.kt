package com.lee.dnf.feature.item.set_search

import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SetItemSearchViewModel @Inject constructor(
    private val repository: ItemRepository
) : BaseViewModel<SetItemSearchContract.State, SetItemSearchContract.Intent, SetItemSearchContract.SideEffect>(
    SetItemSearchContract.State()
) {

    override fun handleIntent(intent: SetItemSearchContract.Intent) {
        when (intent) {
            is SetItemSearchContract.Intent.UpdateQuery -> setState { copy(searchQuery = intent.query) }
            is SetItemSearchContract.Intent.Search -> search()
        }
    }

    private fun search() {
        val query = uiState.value.searchQuery
        if (query.isBlank()) return

        viewModelScope.launch {
            setState { copy(isLoading = true, items = emptyList()) }
            repository.searchSetItems(query)
                .onSuccess { list ->
                    setState { copy(isLoading = false, items = list, errorMessage = null) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }
}
