package com.lee.dnf.feature.job.list

import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.JobRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JobViewModel @Inject constructor(
    private val repository: JobRepository
) : BaseViewModel<JobContract.State, JobContract.Intent, JobContract.SideEffect>(
    JobContract.State()
) {

    init {
        dispatch(JobContract.Intent.LoadJobs)
    }

    override fun handleIntent(intent: JobContract.Intent) {
        when (intent) {
            is JobContract.Intent.LoadJobs -> loadJobs()
        }
    }

    private fun loadJobs() {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            repository.getJobs()
                .onSuccess { list ->
                    setState { copy(isLoading = false, jobs = list) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }
}
