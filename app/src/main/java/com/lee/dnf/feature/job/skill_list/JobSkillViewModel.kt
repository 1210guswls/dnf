package com.lee.dnf.feature.job.skill_list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.repository.JobRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JobSkillViewModel @Inject constructor(
    private val repository: JobRepository,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<JobSkillContract.State, JobSkillContract.Intent, JobSkillContract.SideEffect>(
    JobSkillContract.State()
) {

    init {
        val jobId: String? = savedStateHandle["jobId"]
        val jobGrowId: String? = savedStateHandle["jobGrowId"]
        if (jobId != null) {
            dispatch(JobSkillContract.Intent.LoadSkills(jobId, jobGrowId))
        }
    }

    override fun handleIntent(intent: JobSkillContract.Intent) {
        when (intent) {
            is JobSkillContract.Intent.LoadSkills -> loadSkills(intent.jobId, intent.jobGrowId)
        }
    }

    private fun loadSkills(jobId: String, jobGrowId: String?) {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            repository.getSkillList(jobId, jobGrowId)
                .onSuccess { list ->
                    setState { copy(isLoading = false, skills = list) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }
}
