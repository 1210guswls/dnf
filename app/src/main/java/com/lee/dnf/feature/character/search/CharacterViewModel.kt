package com.lee.dnf.feature.character.search

import androidx.lifecycle.viewModelScope
import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.model.Character
import com.lee.dnf.domain.model.Server
import com.lee.dnf.domain.repository.CharacterRepository
import com.lee.dnf.domain.repository.ServerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterViewModel @Inject constructor(
    private val characterRepository: CharacterRepository,
    private val serverRepository: ServerRepository
) : BaseViewModel<CharacterContract.State, CharacterContract.Intent, CharacterContract.SideEffect>(
    CharacterContract.State()
) {

    init {
        dispatch(CharacterContract.Intent.LoadInitialData)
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
        }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            // Load Servers
            serverRepository.getServers().onSuccess { servers ->
                val allServer = Server("all", "전체")
                val combinedServers = listOf(allServer) + servers
                setState { copy(servers = combinedServers, selectedServer = allServer) }
            }
            // Load Recent Searches
            val recent = characterRepository.getRecentCharacters()
            setState { copy(recentCharacters = recent) }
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
                    setState { copy(isLoading = false, characters = list, errorMessage = null) }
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
            setState { copy(recentCharacters = updatedRecent) }
            setSideEffect(CharacterContract.SideEffect.NavigateToDetail(character.serverId, character.characterId))
        }
    }

    private fun deleteRecent(characterId: String) {
        viewModelScope.launch {
            characterRepository.deleteRecentCharacter(characterId)
            val updatedRecent = characterRepository.getRecentCharacters()
            setState { copy(recentCharacters = updatedRecent) }
        }
    }

    private fun reorderRecent(fromIndex: Int, toIndex: Int) {
        val currentList = uiState.value.recentCharacters.toMutableList()
        if (fromIndex !in currentList.indices || toIndex !in currentList.indices) return
        
        val item = currentList.removeAt(fromIndex)
        currentList.add(toIndex, item)
        
        setState { copy(recentCharacters = currentList) }
        
        viewModelScope.launch {
            characterRepository.updateRecentCharacters(currentList)
        }
    }
}
