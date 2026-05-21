package com.lee.dnf.domain.repository

import com.lee.dnf.domain.model.*

interface JobRepository {
    suspend fun getJobs(): Result<List<Job>>
    suspend fun getSkillList(jobId: String, jobGrowId: String? = null): Result<List<Skill>>
    suspend fun getSkillDetail(jobId: String, skillId: String): Result<SkillDetail>
    
    suspend fun getCharacterBuffEquip(serverId: String, characterId: String): Result<BuffEquip?>
    suspend fun getCharacterBuffAvatar(serverId: String, characterId: String): Result<BuffAvatar?>
    suspend fun getCharacterBuffCreature(serverId: String, characterId: String): Result<BuffCreature?>
}
