package com.lee.dnf.domain.model

data class Skill(
    val skillId: String,
    val name: String,
    val requiredLevel: Int,
    val type: String
) {
    fun getImageUrl(): String = "https://img-api.neople.co.kr/df/skills/$skillId"
}
