package com.gerry.rickmorty.features.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gerry.rickmorty.data.Character
import com.gerry.rickmorty.network.RetrofitClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CharacterListState(
    val isLoading: Boolean = false,
    val characters: List<Character> = emptyList(),
    val error: String? = null,
    val query: String = "",
    val curPage: Int = 1,
    val isEnd: Boolean = false,
    val isLoadingMore: Boolean = false,
)

sealed class CharacterListIntent {
    object LoadCharacters : CharacterListIntent()
    object LoadingMore : CharacterListIntent()
}

class CharacterListViewModel : ViewModel() {
    private val _state = MutableStateFlow(CharacterListState())
    val state: StateFlow<CharacterListState> = _state.asStateFlow()
    val query = MutableStateFlow<String>("")
    val fetchList = mutableListOf<Character>()

    init {
        handleIntent(CharacterListIntent.LoadCharacters)
        viewModelScope.launch {
            query
                .debounce(300)
                .distinctUntilChanged()
                .collectLatest { query ->
                    if (query.isNotEmpty()) {
                        val result = fetchList.filter { it.name.contains(query, ignoreCase = true) }
                        _state.update {
                            it.copy(characters = result)
                        }
                    } else {
                        _state.update { it.copy(characters = fetchList) }
                    }
                }
        }
    }

    fun handleIntent(intent: CharacterListIntent) {
        when (intent) {
            is CharacterListIntent.LoadCharacters -> fetchCharacters(isLoadingMore = false)
            is CharacterListIntent.LoadingMore -> fetchCharacters(isLoadingMore = true)
        }
    }

    fun search(key: String) {
        query.value = key
    }

    private var job: Job? = null
    fun search2(key: String) {
        job?.cancel()
        job = viewModelScope.launch {
            if (key.isNotEmpty()) {
                val result = fetchList.filter { it.name.contains(key, ignoreCase = true) }
                _state.update {
                    it.copy(characters = result)
                }
            } else {
                _state.update { it.copy(characters = fetchList) }
            }
        }
    }

    private fun fetchCharacters(isLoadingMore: Boolean = false) {
        val curState = _state.value
        if (curState.isLoading || curState.isLoadingMore || curState.isEnd) return
        val curPage = curState.curPage
        viewModelScope.launch() {
            _state.value = _state.value.copy(
                isLoading = curPage == 1,
                error = null,
                isLoadingMore = curPage > 1
            )
            try {
                val response = RetrofitClient.api.getCharacters(page = curPage)
                if (curPage == 1) {
                    fetchList.clear()
                }
                fetchList.addAll(response.results)
                _state.value = _state.value.copy(
                    characters = fetchList,
                    curPage = curPage + 1,
                    isEnd = response.results.isEmpty(),
                    isLoadingMore = false,
                    isLoading = false,
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unknown error"
                )
            }
        }
    }
}
