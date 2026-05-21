package com.lee.dnf.feature.item.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ItemDetailViewModel @Inject constructor(
    private val repository: ItemRepository,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<ItemDetailContract.State, ItemDetailContract.Intent, ItemDetailContract.SideEffect>(
    ItemDetailContract.State()
) {

    init {
        val itemId: String? = savedStateHandle["itemId"]
        if (itemId != null) {
            dispatch(ItemDetailContract.Intent.LoadDetail(itemId))
        }
    }

    override fun handleIntent(intent: ItemDetailContract.Intent) {
        when (intent) {
            is ItemDetailContract.Intent.LoadDetail -> loadDetail(intent.itemId)
        }
    }

    private fun loadDetail(itemId: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            repository.getItemDetail(itemId)
                .onSuccess { item ->
                    setState { copy(isLoading = false, item = item) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }
}
