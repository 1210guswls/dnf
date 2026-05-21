package com.lee.dnf.data.repository

import com.lee.dnf.BuildConfig
import com.lee.dnf.data.remote.api.JobApi
import com.lee.dnf.domain.model.*
import com.lee.dnf.domain.repository.JobRepository
import javax.inject.Inject

class JobRepositoryImpl @Inject constructor(
    private val jobApi: JobApi
) : JobRepository {

    override suspend fun getJobs(): Result<List<Job>> {
        return try {
            val response = jobApi.getJobs(BuildConfig.DNF_API_KEY)
            Result.success(response.rows.map { Job(it.jobId, it.jobName, it.rows?.map { g -> JobGrow(g.jobGrowId, g.jobGrowName) } ?: emptyList()) })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSkillList(jobId: String, jobGrowId: String?): Result<List<Skill>> {
        return try {
            val response = jobApi.getSkillList(jobId, jobGrowId, BuildConfig.DNF_API_KEY)
            Result.success(response.skills.map { Skill(it.skillId, it.name, it.requiredLevel, it.type) })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSkillDetail(jobId: String, skillId: String): Result<SkillDetail> {
        return try {
            val dto = jobApi.getSkillDetail(jobId, skillId, BuildConfig.DNF_API_KEY)
            val optionDescTemplate = dto.levelInfo?.optionDesc
            Result.success(SkillDetail(
                skillId, dto.name, dto.type, dto.requiredLevel, dto.desc,
                dto.levelInfo?.rows?.map { row ->
                    val baseStats = mutableListOf<String>()
                    row.coolTime?.let { baseStats.add("쿨타임: ${it}초") }
                    row.castingTime?.let { baseStats.add("캐스팅: ${it}초") }
                    row.consumeMp?.let { baseStats.add("MP 소모: $it") }
                    val baseInfoStr = baseStats.joinToString(" | ")
                    val finalExplain: String
                    if (optionDescTemplate != null && row.optionValue is Map<*, *>) {
                        var tempDesc: String = optionDescTemplate
                        (row.optionValue as Map<*, *>).forEach { entry ->
                            tempDesc = tempDesc.replace("{${entry.key}}", entry.value.toString())
                        }
                        finalExplain = if (baseInfoStr.isNotEmpty()) "$baseInfoStr\n$tempDesc" else tempDesc
                    } else {
                        val extra = row.optionValue?.toString() ?: ""
                        finalExplain = if (baseInfoStr.isNotEmpty()) {
                            if (extra.isNotEmpty()) "$baseInfoStr\n$extra" else baseInfoStr
                        } else extra
                    }
                    SkillLevelInfo(row.level, finalExplain)
                } ?: emptyList()
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCharacterBuffEquip(serverId: String, characterId: String): Result<BuffEquip?> {
        return try {
            val response = jobApi.getCharacterBuffEquip(serverId, characterId, BuildConfig.DNF_API_KEY)
            Result.success(response.skill?.buff?.let { b ->
                BuffEquip(BuffSkillInfo(b.skillInfo.skillId, b.skillInfo.name), b.equipment?.map { Equipment(it.slotName, it.itemName, it.itemRarity, it.reinforce, it.amplifyName, it.refine, it.itemId) } ?: emptyList())
            })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCharacterBuffAvatar(serverId: String, characterId: String): Result<BuffAvatar?> {
        return try {
            val response = jobApi.getCharacterBuffAvatar(serverId, characterId, BuildConfig.DNF_API_KEY)
            Result.success(response.skill?.buff?.let { b ->
                BuffAvatar(BuffSkillInfo(b.skillInfo.skillId, b.skillInfo.name), b.avatar?.map { Avatar(it.slotId, it.itemName, it.itemRarity, it.itemId, it.emblems?.map { em -> Emblem(em.itemName, em.itemRarity) } ?: emptyList()) } ?: emptyList())
            })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCharacterBuffCreature(serverId: String, characterId: String): Result<BuffCreature?> {
        return try {
            val response = jobApi.getCharacterBuffCreature(serverId, characterId, BuildConfig.DNF_API_KEY)
            Result.success(response.skill?.buff?.let { b ->
                BuffCreature(BuffSkillInfo(b.skillInfo.skillId, b.skillInfo.name), b.creature?.map { Creature(it.itemName, it.itemRarity, it.itemId) } ?: emptyList())
            })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
