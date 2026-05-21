package com.lee.dnf.feature.job.skill_detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.JobRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JobSkillDetailViewModel @Inject constructor(
    private val repository: JobRepository,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<JobSkillDetailContract.State, JobSkillDetailContract.Intent, JobSkillDetailContract.SideEffect>(
    JobSkillDetailContract.State()
) {

    init {
        val jobId: String? = savedStateHandle["jobId"]
        val skillId: String? = savedStateHandle["skillId"]
        if (jobId != null && skillId != null) {
            dispatch(JobSkillDetailContract.Intent.LoadDetail(jobId, skillId))
        }
    }

    override fun handleIntent(intent: JobSkillDetailContract.Intent) {
        when (intent) {
            is JobSkillDetailContract.Intent.LoadDetail -> loadDetail(intent.jobId, intent.skillId)
        }
    }

    private fun loadDetail(jobId: String, skillId: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            repository.getSkillDetail(jobId, skillId)
                .onSuccess { detail ->
                    setState { copy(isLoading = false, skillDetail = detail) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }
}
