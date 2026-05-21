package com.lee.dnf.domain.repository

import com.lee.dnf.domain.model.*

interface CharacterRepository {
    suspend fun searchCharacters(
        serverId: String,
        characterName: String,
        wordType: String = "match",
        limit: Int = 10
    ): Result<List<Character>>

    suspend fun getCharacterBaseInfo(serverId: String, characterId: String): Result<Character>
    suspend fun getCharacterStatus(serverId: String, characterId: String): Result<CharacterStatus>
    suspend fun getCharacterEquipment(serverId: String, characterId: String): Result<List<Equipment>>
    suspend fun getCharacterAvatar(serverId: String, characterId: String): Result<List<Avatar>>
    suspend fun getCharacterCreature(serverId: String, characterId: String): Result<Creature?>
    suspend fun getCharacterOath(serverId: String, characterId: String): Result<CharacterOath>
    suspend fun getCharacterMist(serverId: String, characterId: String): Result<MistAssimilation>
    suspend fun getCharacterTimeline(serverId: String, characterId: String, limit: Int = 20, next: String? = null): Result<CharacterTimeline>
    suspend fun getCharacterSkillStyle(serverId: String, characterId: String): Result<SkillStyle>
    
    suspend fun searchCharactersByFame(
        serverId: String,
        minFame: Int? = null,
        maxFame: Int? = null
    ): Result<List<Character>>

    // Recent search history (local)
    suspend fun getRecentCharacters(): List<Character>
    suspend fun saveRecentCharacter(character: Character)
    suspend fun deleteRecentCharacter(characterId: String)
    suspend fun updateRecentCharacters(list: List<Character>)
}
