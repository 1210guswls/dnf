package com.lee.dnf.feature.job.skill_list

import com.lee.dnf.core.base.UiIntent
import com.lee.dnf.core.base.UiSideEffect
import com.lee.dnf.core.base.UiState
import com.lee.dnf.domain.model.Skill

class JobSkillContract {
    data class State(
        val isLoading: Boolean = false,
        val skills: List<Skill> = emptyList(),
        val errorMessage: String? = null
    ) : UiState

    sealed class Intent : UiIntent {
        data class LoadSkills(val jobId: String, val jobGrowId: String? = null) : Intent()
    }

    sealed class SideEffect : UiSideEffect
}
