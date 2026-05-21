package com.lee.dnf.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.lee.dnf.BuildConfig
import com.lee.dnf.data.remote.api.CharacterApi
import com.lee.dnf.domain.model.*
import com.lee.dnf.domain.repository.CharacterRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class CharacterRepositoryImpl @Inject constructor(
    private val characterApi: CharacterApi,
    @ApplicationContext private val context: Context
) : CharacterRepository {

    private val prefs = context.getSharedPreferences("dnf_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    override suspend fun getRecentCharacters(): List<Character> {
        val json = prefs.getString("recent_chars", null) ?: return emptyList()
        val type = object : TypeToken<List<Character>>() {}.type
        return gson.fromJson(json, type)
    }

    override suspend fun saveRecentCharacter(character: Character) {
        val current = getRecentCharacters().toMutableList()
        current.removeAll { it.characterId == character.characterId }
        current.add(0, character)
        prefs.edit().putString("recent_chars", gson.toJson(current)).apply()
    }

    override suspend fun deleteRecentCharacter(characterId: String) {
        val current = getRecentCharacters().toMutableList()
        current.removeAll { it.characterId == characterId }
        prefs.edit().putString("recent_chars", gson.toJson(current)).apply()
    }

    override suspend fun updateRecentCharacters(list: List<Character>) {
        prefs.edit().putString("recent_chars", gson.toJson(list)).apply()
    }

    override suspend fun searchCharacters(
        serverId: String,
        characterName: String,
        wordType: String,
        limit: Int
    ): Result<List<Character>> {
        return try {
            val response = characterApi.searchCharacters(
                serverId = serverId,
                characterName = characterName,
                wordType = wordType,
                limit = limit,
                apiKey = BuildConfig.DNF_API_KEY
            )
            Result.success(response.rows.map { dto ->
                Character(dto.serverId, dto.characterId, dto.characterName, dto.level, dto.jobId, dto.jobName, dto.jobGrowId, dto.jobGrowName, dto.fame)
            })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCharacterBaseInfo(serverId: String, characterId: String): Result<Character> {
        return try {
            val dto = characterApi.getCharacterBaseInfo(serverId, characterId, BuildConfig.DNF_API_KEY)
            Result.success(Character(dto.serverId, dto.characterId, dto.characterName, dto.level, dto.jobId, dto.jobName, dto.jobGrowId, dto.jobGrowName, dto.fame))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCharacterStatus(serverId: String, characterId: String): Result<CharacterStatus> {
        return try {
            val response = characterApi.getCharacterStatus(serverId, characterId, BuildConfig.DNF_API_KEY)
            Result.success(CharacterStatus(
                buff = response.buff.map { Stat(it.name, it.value) },
                status = response.status.map { Stat(it.name, it.value) }
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCharacterEquipment(serverId: String, characterId: String): Result<List<Equipment>> {
        return try {
            val response = characterApi.getCharacterEquipment(serverId, characterId, BuildConfig.DNF_API_KEY)
            Result.success(response.equipment.map { dto ->
                Equipment(dto.slotName, dto.itemName, dto.itemRarity, dto.reinforce, dto.amplifyName, dto.refine, dto.itemId)
            })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCharacterAvatar(serverId: String, characterId: String): Result<List<Avatar>> {
        return try {
            val response = characterApi.getCharacterAvatar(serverId, characterId, BuildConfig.DNF_API_KEY)
            Result.success(response.avatar.map { dto ->
                Avatar(dto.slotName, dto.itemName, dto.itemRarity, dto.itemId, dto.emblems?.map { Emblem(it.itemName, it.itemRarity) } ?: emptyList())
            })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCharacterCreature(serverId: String, characterId: String): Result<Creature?> {
        return try {
            val response = characterApi.getCharacterCreature(serverId, characterId, BuildConfig.DNF_API_KEY)
            Result.success(response.creature?.let { Creature(it.itemName, it.itemRarity, it.itemId) })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCharacterOath(serverId: String, characterId: String): Result<CharacterOath> {
        return try {
            val response = characterApi.getCharacterOath(serverId, characterId, BuildConfig.DNF_API_KEY)
            val oathData = response.oath
            Result.success(CharacterOath(
                oath = oathData?.info?.let { OathInfo(it.itemId, it.itemName, it.itemRarity, it.setPoint) },
                decisions = oathData?.crystal?.map { c -> OathDecision(c.slotNo, c.itemId, c.itemName, c.itemRarity, c.tune?.setPoint ?: 0) } ?: emptyList()
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCharacterMist(serverId: String, characterId: String): Result<MistAssimilation> {
        return try {
            val response = characterApi.getCharacterMist(serverId, characterId, BuildConfig.DNF_API_KEY)
            val mistData = response.mistAssimilation
            if (mistData != null) {
                Result.success(MistAssimilation(mistData.level, mistData.expRate ?: "0%", mistData.status?.map { MistStat(it.name, it.value.toString()) } ?: emptyList()))
            } else {
                Result.failure(Exception("데이터 없음"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCharacterTimeline(serverId: String, characterId: String, limit: Int, next: String?): Result<CharacterTimeline> {
        return try {
            val response = characterApi.getCharacterTimeline(serverId, characterId, limit, next = next, apiKey = BuildConfig.DNF_API_KEY)
            Result.success(CharacterTimeline(
                events = response.timeline.rows.map { dto ->
                    val detail = when {
                        dto.data?.itemName != null -> "[${dto.data.itemRarity}] ${dto.data.itemName}"
                        dto.data?.dungeonName != null -> "${dto.data.dungeonName} 클리어"
                        else -> ""
                    }
                    TimelineEvent(dto.name, dto.date, detail, dto.data?.itemId)
                },
                nextCursor = response.timeline.next
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCharacterSkillStyle(serverId: String, characterId: String): Result<SkillStyle> {
        return try {
            val response = characterApi.getCharacterSkillStyle(serverId, characterId, BuildConfig.DNF_API_KEY)
            Result.success(SkillStyle(
                active = response.skill.style.active.map { s -> SkillInfo(s.skillId, s.name, s.level, s.requiredLevel) },
                passive = response.skill.style.passive.map { s -> SkillInfo(s.skillId, s.name, s.level, s.requiredLevel) }
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun searchCharactersByFame(serverId: String, minFame: Int?, maxFame: Int?): Result<List<Character>> {
        return try {
            val response = characterApi.searchCharactersByFame(serverId, minFame, maxFame, apiKey = BuildConfig.DNF_API_KEY)
            Result.success(response.rows.map { Character(it.serverId, it.characterId, it.characterName, it.level, it.jobId, it.jobName, it.jobGrowId, it.jobGrowName, it.fame) })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
