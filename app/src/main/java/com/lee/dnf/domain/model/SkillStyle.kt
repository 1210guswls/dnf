package com.lee.dnf.domain.model

data class SkillStyle(
    val active: List<SkillInfo>,
    val passive: List<SkillInfo>
)

data class SkillInfo(
    val skillId: String,
    val name: String,
    val level: Int,
    val requiredLevel: Int
)
