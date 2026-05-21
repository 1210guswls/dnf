package com.lee.dnf.domain.model

data class CharacterTimeline(
    val events: List<TimelineEvent>,
    val nextCursor: String?
)

data class TimelineEvent(
    val name: String,
    val date: String,
    val detail: String,
    val itemId: String? = null
) {
    fun getImageUrl(): String? = itemId?.let { "https://img-api.neople.co.kr/df/items/$it" }
}
