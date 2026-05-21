package com.lee.dnf.data.remote.model

import com.google.gson.annotations.SerializedName

data class CharacterResponse(
    @SerializedName("rows") val rows: List<CharacterDto>
)

data class CharacterDto(
    @SerializedName("serverId") val serverId: String,
    @SerializedName("characterId") val characterId: String,
    @SerializedName("characterName") val characterName: String,
    @SerializedName("level") val level: Int,
    @SerializedName("jobId") val jobId: String,
    @SerializedName("jobName") val jobName: String,
    @SerializedName("jobGrowId") val jobGrowId: String,
    @SerializedName("jobGrowName") val jobGrowName: String,
    @SerializedName("fame") val fame: Int? = null
)

data class StatusResponse(
    @SerializedName("buff") val buff: List<StatDto>,
    @SerializedName("status") val status: List<StatDto>
)

data class EquipmentResponse(
    @SerializedName("equipment") val equipment: List<EquipmentDto>
)

data class EquipmentDto(
    @SerializedName("itemAvailableLevel") val itemAvailableLevel: Int,
    @SerializedName("itemExplain") val itemExplain: String?,
    @SerializedName("itemId") val itemId: String,
    @SerializedName("itemName") val itemName: String,
    @SerializedName("itemRarity") val itemRarity: String,
    @SerializedName("itemType") val itemType: String,
    @SerializedName("itemTypeDetail") val itemTypeDetail: String,
    @SerializedName("slotId") val slotId: String,
    @SerializedName("slotName") val slotName: String,
    @SerializedName("reinforce") val reinforce: Int,
    @SerializedName("amplifyName") val amplifyName: String?,
    @SerializedName("refine") val refine: Int
)

data class AvatarResponse(
    @SerializedName("avatar") val avatar: List<AvatarDto>
)

data class AvatarDto(
    @SerializedName("slotId") val slotId: String,
    @SerializedName("slotName") val slotName: String,
    @SerializedName("itemId") val itemId: String,
    @SerializedName("itemName") val itemName: String,
    @SerializedName("itemRarity") val itemRarity: String,
    @SerializedName("clone") val clone: CloneDto?,
    @SerializedName("emblems") val emblems: List<EmblemDto>?
)

data class CloneDto(
    @SerializedName("itemId") val itemId: String?,
    @SerializedName("itemName") val itemName: String?
)

data class EmblemDto(
    @SerializedName("slotNo") val slotNo: Int,
    @SerializedName("slotColor") val slotColor: String,
    @SerializedName("itemName") val itemName: String,
    @SerializedName("itemRarity") val itemRarity: String
)

data class CreatureResponse(
    @SerializedName("creature") val creature: CreatureDto?
)

data class CreatureDto(
    @SerializedName("itemId") val itemId: String,
    @SerializedName("itemName") val itemName: String,
    @SerializedName("itemRarity") val itemRarity: String,
    @SerializedName("clone") val clone: CloneDto?
)

data class OathResponse(
    @SerializedName("oath") val oath: OathDataDto?
)

data class OathDataDto(
    @SerializedName("info") val info: OathInfoDto?,
    @SerializedName("crystal") val crystal: List<OathCrystalDto>?
)

data class OathInfoDto(
    @SerializedName("itemId") val itemId: String,
    @SerializedName("itemName") val itemName: String,
    @SerializedName("itemRarity") val itemRarity: String,
    @SerializedName("setPoint") val setPoint: Int
)

data class OathCrystalDto(
    @SerializedName("slotNo") val slotNo: Int,
    @SerializedName("itemId") val itemId: String,
    @SerializedName("itemName") val itemName: String,
    @SerializedName("itemRarity") val itemRarity: String,
    @SerializedName("tune") val tune: OathTuneDto?
)

data class OathTuneDto(
    @SerializedName("level") val level: Int,
    @SerializedName("setPoint") val setPoint: Int
)

data class MistResponse(
    @SerializedName("mistAssimilation") val mistAssimilation: MistAssimilationDto?
)

data class MistAssimilationDto(
    @SerializedName("level") val level: Int,
    @SerializedName("expRate") val expRate: String?,
    @SerializedName("status") val status: List<ItemStatDto>?
)

data class TimelineResponse(
    @SerializedName("serverId") val serverId: String,
    @SerializedName("characterId") val characterId: String,
    @SerializedName("characterName") val characterName: String,
    @SerializedName("timeline") val timeline: TimelineRowsDto
)

data class TimelineRowsDto(
    @SerializedName("rows") val rows: List<TimelineEventDto>,
    @SerializedName("next") val next: String?
)

data class TimelineEventDto(
    @SerializedName("code") val code: Int,
    @SerializedName("name") val name: String,
    @SerializedName("date") val date: String,
    @SerializedName("data") val data: TimelineDataDto?
)

data class TimelineDataDto(
    @SerializedName("itemId") val itemId: String?,
    @SerializedName("itemName") val itemName: String?,
    @SerializedName("itemRarity") val itemRarity: String?,
    @SerializedName("channelName") val channelName: String?,
    @SerializedName("channelNo") val channelNo: Int?,
    @SerializedName("dungeonName") val dungeonName: String?
)

data class SkillStyleResponse(
    @SerializedName("skill") val skill: SkillStyleDto
)

data class SkillStyleDto(
    @SerializedName("hash") val hash: String,
    @SerializedName("style") val style: StyleDto
)

data class StyleDto(
    @SerializedName("active") val active: List<ActiveSkillDto>,
    @SerializedName("passive") val passive: List<PassiveSkillDto>
)

data class ActiveSkillDto(
    @SerializedName("skillId") val skillId: String,
    @SerializedName("name") val name: String,
    @SerializedName("level") val level: Int,
    @SerializedName("requiredLevel") val requiredLevel: Int
)

data class PassiveSkillDto(
    @SerializedName("skillId") val skillId: String,
    @SerializedName("name") val name: String,
    @SerializedName("level") val level: Int,
    @SerializedName("requiredLevel") val requiredLevel: Int
)
