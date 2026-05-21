package com.lee.dnf.data.remote.model

import com.google.gson.annotations.SerializedName

data class JobResponse(
    @SerializedName("rows") val rows: List<JobDto>
)

data class JobDto(
    @SerializedName("jobId") val jobId: String,
    @SerializedName("jobName") val jobName: String,
    @SerializedName("rows") val rows: List<JobGrowDto>?
)

data class JobGrowDto(
    @SerializedName("jobGrowId") val jobGrowId: String,
    @SerializedName("jobGrowName") val jobGrowName: String
)

data class SkillListResponse(
    @SerializedName("skills") val skills: List<SkillDto>
)

data class SkillDto(
    @SerializedName("skillId") val skillId: String,
    @SerializedName("name") val name: String,
    @SerializedName("requiredLevel") val requiredLevel: Int,
    @SerializedName("type") val type: String
)

data class SkillDetailDto(
    @SerializedName("name") val name: String,
    @SerializedName("type") val type: String,
    @SerializedName("desc") val desc: String?,
    @SerializedName("requiredLevel") val requiredLevel: Int,
    @SerializedName("levelInfo") val levelInfo: SkillLevelRowsDto?
)

data class SkillLevelRowsDto(
    @SerializedName("optionDesc") val optionDesc: String?,
    @SerializedName("rows") val rows: List<SkillLevelRowDto>?
)

data class SkillLevelRowDto(
    @SerializedName("level") val level: Int,
    @SerializedName("consumeMp") val consumeMp: Any?,
    @SerializedName("coolTime") val coolTime: Any?,
    @SerializedName("castingTime") val castingTime: Any?,
    @SerializedName("optionValue") val optionValue: Any?
)

data class BuffEquipResponse(
    @SerializedName("skill") val skill: BuffSkillWrapperDto?
)

data class BuffSkillWrapperDto(
    @SerializedName("buff") val buff: BuffSkillDetailDto?
)

data class BuffSkillDetailDto(
    @SerializedName("skillInfo") val skillInfo: BuffInfoDto,
    @SerializedName("equipment") val equipment: List<EquipmentDto>?,
    @SerializedName("avatar") val avatar: List<AvatarDto>?,
    @SerializedName("creature") val creature: List<CreatureDto>?
)

data class BuffInfoDto(
    @SerializedName("skillId") val skillId: String,
    @SerializedName("name") val name: String
)
