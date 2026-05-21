package com.lee.dnf.feature.main

import com.lee.dnf.core.base.UiIntent
import com.lee.dnf.core.base.UiSideEffect
import com.lee.dnf.core.base.UiState
import com.lee.dnf.domain.model.DnfFeature

class MainContract {
    data class State(
        val features: List<DnfFeature> = emptyList()
    ) : UiState

    sealed class Intent : UiIntent {
        data class ClickFeature(val route: String) : Intent()
    }

    sealed class SideEffect : UiSideEffect {
        data class NavigateTo(val route: String) : SideEffect()
    }
}
