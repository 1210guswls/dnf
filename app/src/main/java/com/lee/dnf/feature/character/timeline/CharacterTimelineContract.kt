package com.lee.dnf.feature.character.timeline

import com.lee.dnf.core.base.UiIntent
import com.lee.dnf.core.base.UiSideEffect
import com.lee.dnf.core.base.UiState
import com.lee.dnf.domain.model.TimelineEvent

class CharacterTimelineContract {
    data class State(
        val isLoading: Boolean = false,
        val isPaging: Boolean = false,
        val events: List<TimelineEvent> = emptyList(),
        val nextCursor: String? = null,
        val errorMessage: String? = null
    ) : UiState

    sealed class Intent : UiIntent {
        data class LoadTimeline(val serverId: String, val characterId: String) : Intent()
        object LoadMore : Intent()
    }

    sealed class SideEffect : UiSideEffect
}
