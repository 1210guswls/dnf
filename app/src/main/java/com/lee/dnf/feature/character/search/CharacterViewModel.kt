package com.lee.dnf.feature.character.search

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.model.Character
import com.lee.dnf.domain.model.Server
import com.lee.dnf.domain.repository.CharacterRepository
import com.lee.dnf.domain.repository.ServerRepository
import com.lee.dnf.feature.character.dundam.DundamFetcher
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterViewModel @Inject constructor(
    private val characterRepository: CharacterRepository,
    private val serverRepository: ServerRepository,
    @ApplicationContext context: Context
) : BaseViewModel<CharacterContract.State, CharacterContract.Intent, CharacterContract.SideEffect>(
    CharacterContract.State()
) {

    private val dundamFetcher = DundamFetcher(context)

    init {
        dispatch(CharacterContract.Intent.LoadInitialData)

        // 개별 실시간 리스너는 그대로 유지하여 사용자가 단일 진입 시에도 반응하도록 처리
        viewModelScope.launch {
            dundamFetcher.dundamInfo.collect { info ->
                if (info != null && info.damage != "조회 중...") {
                    updateCharacterWithDundam(info.characterId, info.damage, info.ranking)
                }
            }
        }
    }

    override fun handleIntent(intent: CharacterContract.Intent) {
        when (intent) {
            is CharacterContract.Intent.LoadInitialData -> loadInitialData()
            is CharacterContract.Intent.SelectServer -> setState { copy(selectedServer = intent.server) }
            is CharacterContract.Intent.UpdateSearchQuery -> setState { copy(searchQuery = intent.query) }
            is CharacterContract.Intent.Search -> searchCharacters()
            is CharacterContract.Intent.ClickCharacter -> saveAndNavigate(intent.character)
            is CharacterContract.Intent.DeleteRecent -> deleteRecent(intent.characterId)
            is CharacterContract.Intent.ReorderRecent -> reorderRecent(intent.fromIndex, intent.toIndex)
            is CharacterContract.Intent.RefreshAllDundam -> refreshAllDundam()
            is CharacterContract.Intent.ChangeSortOrder -> changeSortOrder(intent.sortOrder)
        }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            if (uiState.value.servers.isEmpty()) {
                serverRepository.getServers().onSuccess { servers ->
                    val allServer = Server("all", "전체")
                    val combinedServers = listOf(allServer) + servers
                    setState { copy(servers = combinedServers, selectedServer = allServer) }
                }
            }
            val recent = characterRepository.getRecentCharacters()
            updateListAndSort(recent)
        }
    }

    private fun searchCharacters() {
        val serverId = uiState.value.selectedServer?.serverId ?: "all"
        val query = uiState.value.searchQuery
        if (query.isBlank()) return

        viewModelScope.launch {
            setState { copy(isLoading = true, characters = emptyList()) }
            characterRepository.searchCharacters(serverId, query)
                .onSuccess { list ->
                    val recentMap = uiState.value.recentCharacters.associateBy { it.characterId }
                    val enrichedList = list.map { char -> recentMap[char.characterId] ?: char }
                    setState { copy(isLoading = false, characters = enrichedList, errorMessage = null) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }

    private fun saveAndNavigate(character: Character) {
        viewModelScope.launch {
            characterRepository.saveRecentCharacter(character)
            val updatedRecent = characterRepository.getRecentCharacters()
            updateListAndSort(updatedRecent)
            setSideEffect(CharacterContract.SideEffect.NavigateToDetail(character.serverId, character.characterId))
        }
    }

    private fun deleteRecent(characterId: String) {
        viewModelScope.launch {
            characterRepository.deleteRecentCharacter(characterId)
            val updatedRecent = characterRepository.getRecentCharacters()
            updateListAndSort(updatedRecent)
        }
    }

    private fun reorderRecent(fromIndex: Int, toIndex: Int) {
        val currentList = uiState.value.recentCharacters.toMutableList()
        if (fromIndex !in currentList.indices || toIndex !in currentList.indices) return

        val item = currentList.removeAt(fromIndex)
        currentList.add(toIndex, item)

        setState { copy(recentCharacters = currentList, sortOrder = CharacterContract.SortOrder.RECENT) }

        viewModelScope.launch {
            characterRepository.updateRecentCharacters(currentList)
        }
    }

    private fun changeSortOrder(order: CharacterContract.SortOrder) {
        setState { copy(sortOrder = order) }
        updateListAndSort(uiState.value.recentCharacters)
    }

    private fun updateListAndSort(newList: List<Character>) {
        val sortedList = when (uiState.value.sortOrder) {
            CharacterContract.SortOrder.RECENT -> newList
            CharacterContract.SortOrder.DAMAGE -> {
                newList.sortedWith(compareByDescending<Character> {
                    it.dundamDamage?.replace(Regex("[^0-9.]"), "")?.toDoubleOrNull() ?: 0.0
                }.thenByDescending { it.fame ?: 0 })
            }
            CharacterContract.SortOrder.FAME -> {
                newList.sortedByDescending { it.fame ?: 0 }
            }
        }

        val recentMap = sortedList.associateBy { it.characterId }
        val updatedSearchList = uiState.value.characters.map { recentMap[it.characterId] ?: it }

        setState {
            copy(
                recentCharacters = sortedList,
                characters = updatedSearchList
            )
        }
    }

    // 💡 [수리 핵심] 순차적 동기화 메커니즘을 적용한 갱신 루프
    private fun refreshAllDundam() {
        val recentList = uiState.value.recentCharacters
        if (recentList.isEmpty() || uiState.value.isRefreshingDundam) return

        viewModelScope.launch {
            setState {
                copy(
                    isRefreshingDundam = true,
                    refreshTotal = recentList.size,
                    refreshProgress = 0
                )
            }

            recentList.forEachIndexed { index, char ->
                // 현재 페칭 대상 ID 마킹
                setState { copy(currentlyRefreshingId = char.characterId) }

                // 단일 웹뷰 자원 확보 후 호출
                dundamFetcher.fetch(char.serverId, char.characterId)

                // 🎯 8초 무조건 대기 대신, 결과 플로우가 방출되어 완료 값을 내보낼 때까지 반응형 대기 권한 이양
                dundamFetcher.dundamInfo
                    .filterNotNull()
                    .filter { it.characterId == char.characterId && it.damage != "조회 중..." }
                    .first() // 조건 충족하는 첫 데이터가 오면 중단하고 풀림

                // 연산이 완료된 직후 안전하게 프로그레스 인덱스 업그레이드
                setState { copy(refreshProgress = index + 1) }
            }

            setState {
                copy(
                    isRefreshingDundam = false,
                    currentlyRefreshingId = null,
                    refreshProgress = 0,
                    refreshTotal = 0
                )
            }
        }
    }

    private fun updateCharacterWithDundam(characterId: String, damage: String, rank: String) {
        viewModelScope.launch {
            val currentRecent = characterRepository.getRecentCharacters().toMutableList()
            val recentIdx = currentRecent.indexOfFirst { it.characterId == characterId }
            if (recentIdx != -1) {
                val updatedChar = currentRecent[recentIdx].copy(dundamDamage = damage, dundamRank = rank)
                currentRecent[recentIdx] = updatedChar
                characterRepository.updateRecentCharacters(currentRecent)

                updateListAndSort(currentRecent)
            }
        }
    }
}