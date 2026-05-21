package com.lee.dnf.domain.model

data class BuffSkillInfo(
    val skillId: String,
    val skillName: String
)

data class BuffEquip(
    val info: BuffSkillInfo,
    val equipment: List<Equipment>
)

data class BuffAvatar(
    val info: BuffSkillInfo,
    val avatars: List<Avatar>
)

data class BuffCreature(
    val info: BuffSkillInfo,
    val creatures: List<Creature>
)
