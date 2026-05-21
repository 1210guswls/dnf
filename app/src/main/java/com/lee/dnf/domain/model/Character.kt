package com.lee.dnf.domain.model

data class Character(
    val serverId: String,
    val characterId: String,
    val characterName: String,
    val level: Int,
    val jobId: String,
    val jobName: String,
    val jobGrowId: String,
    val jobGrowName: String,
    val fame: Int? = null
) {
    fun getImageUrl(zoom: Int = 1): String {
        return "https://img-api.neople.co.kr/df/servers/$serverId/characters/$characterId?zoom=$zoom"
    }
}
