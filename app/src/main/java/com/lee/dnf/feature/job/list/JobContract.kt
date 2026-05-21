package com.lee.dnf.feature.job.list

import com.lee.dnf.core.base.UiIntent
import com.lee.dnf.core.base.UiSideEffect
import com.lee.dnf.core.base.UiState
import com.lee.dnf.domain.model.Job

class JobContract {
    data class State(
        val isLoading: Boolean = false,
        val jobs: List<Job> = emptyList(),
        val errorMessage: String? = null
    ) : UiState

    sealed class Intent : UiIntent {
        object LoadJobs : Intent()
    }

    sealed class SideEffect : UiSideEffect
}
