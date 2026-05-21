package com.lee.dnf.feature.item.set_detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SetItemDetailViewModel @Inject constructor(
    private val repository: ItemRepository,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<SetItemDetailContract.State, SetItemDetailContract.Intent, SetItemDetailContract.SideEffect>(
    SetItemDetailContract.State()
) {

    init {
        val setItemId: String? = savedStateHandle["setItemId"]
        if (setItemId != null) {
            dispatch(SetItemDetailContract.Intent.LoadDetail(setItemId))
        }
    }

    override fun handleIntent(intent: SetItemDetailContract.Intent) {
        when (intent) {
            is SetItemDetailContract.Intent.LoadDetail -> loadDetail(intent.setItemId)
        }
    }

    private fun loadDetail(setItemId: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            repository.getSetItemDetail(setItemId)
                .onSuccess { item ->
                    setState { copy(isLoading = false, item = item) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }
}
