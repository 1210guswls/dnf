package com.lee.dnf.domain.model

data class SkillDetail(
    val skillId: String,
    val name: String,
    val type: String,
    val requiredLevel: Int,
    val explain: String?,
    val levelInfo: List<SkillLevelInfo>
) {
    fun getImageUrl(): String = "https://img-api.neople.co.kr/df/skills/$skillId"
}

data class SkillLevelInfo(
    val level: Int,
    val explain: String?
)
