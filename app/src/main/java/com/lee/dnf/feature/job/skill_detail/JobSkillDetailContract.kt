package com.lee.dnf.feature.job.skill_detail

import com.lee.dnf.core.base.UiIntent
import com.lee.dnf.core.base.UiSideEffect
import com.lee.dnf.core.base.UiState
import com.lee.dnf.domain.model.SkillDetail

class JobSkillDetailContract {
    data class State(
        val isLoading: Boolean = false,
        val skillDetail: SkillDetail? = null,
        val errorMessage: String? = null
    ) : UiState

    sealed class Intent : UiIntent {
        data class LoadDetail(val jobId: String, val skillId: String) : Intent()
    }

    sealed class SideEffect : UiSideEffect
}
