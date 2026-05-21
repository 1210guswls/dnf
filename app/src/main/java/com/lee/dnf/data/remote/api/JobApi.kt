package com.lee.dnf.data.remote.api

import com.lee.dnf.data.remote.model.*
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface JobApi {
    @GET("df/jobs")
    suspend fun getJobs(
        @Query("apikey") apiKey: String
    ): JobResponse

    @GET("df/skills/{jobId}")
    suspend fun getSkillList(
        @Path("jobId") jobId: String,
        @Query("jobGrowId") jobGrowId: String? = null,
        @Query("apikey") apiKey: String
    ): SkillListResponse

    @GET("df/skills/{jobId}/{skillId}")
    suspend fun getSkillDetail(
        @Path("jobId") jobId: String,
        @Path("skillId") skillId: String,
        @Query("apikey") apiKey: String
    ): SkillDetailDto

    @GET("df/servers/{serverId}/characters/{characterId}/skill/buff/equip/equipment")
    suspend fun getCharacterBuffEquip(
        @Path("serverId") serverId: String,
        @Path("characterId") characterId: String,
        @Query("apikey") apiKey: String
    ): BuffEquipResponse

    @GET("df/servers/{serverId}/characters/{characterId}/skill/buff/equip/avatar")
    suspend fun getCharacterBuffAvatar(
        @Path("serverId") serverId: String,
        @Path("characterId") characterId: String,
        @Query("apikey") apiKey: String
    ): BuffEquipResponse

    @GET("df/servers/{serverId}/characters/{characterId}/skill/buff/equip/creature")
    suspend fun getCharacterBuffCreature(
        @Path("serverId") serverId: String,
        @Path("characterId") characterId: String,
        @Query("apikey") apiKey: String
    ): BuffEquipResponse
}
