package com.lee.dnf.data.remote.api

import com.lee.dnf.data.remote.model.*
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface CharacterApi {
    @GET("df/servers/{serverId}/characters")
    suspend fun searchCharacters(
        @Path("serverId") serverId: String,
        @Query("characterName") characterName: String,
        @Query("jobId") jobId: String? = null,
        @Query("jobGrowId") jobGrowId: String? = null,
        @Query("isAllJobGrow") isAllJobGrow: Boolean? = null,
        @Query("wordType") wordType: String? = "match",
        @Query("limit") limit: Int? = 10,
        @Query("apikey") apiKey: String
    ): CharacterResponse

    @GET("df/servers/{serverId}/characters/{characterId}")
    suspend fun getCharacterBaseInfo(
        @Path("serverId") serverId: String,
        @Path("characterId") characterId: String,
        @Query("apikey") apiKey: String
    ): CharacterDto

    @GET("df/servers/{serverId}/characters/{characterId}/status")
    suspend fun getCharacterStatus(
        @Path("serverId") serverId: String,
        @Path("characterId") characterId: String,
        @Query("apikey") apiKey: String
    ): StatusResponse

    @GET("df/servers/{serverId}/characters/{characterId}/equip/equipment")
    suspend fun getCharacterEquipment(
        @Path("serverId") serverId: String,
        @Path("characterId") characterId: String,
        @Query("apikey") apiKey: String
    ): EquipmentResponse

    @GET("df/servers/{serverId}/characters/{characterId}/equip/avatar")
    suspend fun getCharacterAvatar(
        @Path("serverId") serverId: String,
        @Path("characterId") characterId: String,
        @Query("apikey") apiKey: String
    ): AvatarResponse

    @GET("df/servers/{serverId}/characters/{characterId}/equip/creature")
    suspend fun getCharacterCreature(
        @Path("serverId") serverId: String,
        @Path("characterId") characterId: String,
        @Query("apikey") apiKey: String
    ): CreatureResponse

    @GET("df/servers/{serverId}/characters/{characterId}/equip/oath")
    suspend fun getCharacterOath(
        @Path("serverId") serverId: String,
        @Path("characterId") characterId: String,
        @Query("apikey") apiKey: String
    ): OathResponse

    @GET("df/servers/{serverId}/characters/{characterId}/equip/mist-assimilation")
    suspend fun getCharacterMist(
        @Path("serverId") serverId: String,
        @Path("characterId") characterId: String,
        @Query("apikey") apiKey: String
    ): MistResponse

    @GET("df/servers/{serverId}/characters/{characterId}/timeline")
    suspend fun getCharacterTimeline(
        @Path("serverId") serverId: String,
        @Path("characterId") characterId: String,
        @Query("limit") limit: Int = 10,
        @Query("code") code: String? = null,
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null,
        @Query("next") next: String? = null,
        @Query("apikey") apiKey: String
    ): TimelineResponse

    @GET("df/servers/{serverId}/characters-fame")
    suspend fun searchCharactersByFame(
        @Path("serverId") serverId: String,
        @Query("minFame") minFame: Int? = null,
        @Query("maxFame") maxFame: Int? = null,
        @Query("jobId") jobId: String? = null,
        @Query("jobGrowId") jobGrowId: String? = null,
        @Query("isAllJobGrow") isAllJobGrow: Boolean? = null,
        @Query("limit") limit: Int? = 10,
        @Query("apikey") apiKey: String
    ): CharacterResponse

    @GET("df/servers/{serverId}/characters/{characterId}/skill/style")
    suspend fun getCharacterSkillStyle(
        @Path("serverId") serverId: String,
        @Path("characterId") characterId: String,
        @Query("apikey") apiKey: String
    ): SkillStyleResponse
}
