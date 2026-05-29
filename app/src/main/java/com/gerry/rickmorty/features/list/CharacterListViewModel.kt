package com.gerry.rickmorty.features.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gerry.rickmorty.data.Character
import com.gerry.rickmorty.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CharacterListState(
    val isLoading: Boolean = false,
    val characters: List<Character> = emptyList(),
    val error: String? = null
)

sealed class CharacterListIntent {
    object LoadCharacters : CharacterListIntent()
}

class CharacterListViewModel : ViewModel() {
    private val _state = MutableStateFlow(CharacterListState())
    val state: StateFlow<CharacterListState> = _state.asStateFlow()

    init {
        handleIntent(CharacterListIntent.LoadCharacters)
    }

    fun handleIntent(intent: CharacterListIntent) {
        when (intent) {
            is CharacterListIntent.LoadCharacters -> fetchCharacters()
        }
    }

    private fun fetchCharacters() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val response = RetrofitClient.api.getCharacters()
                _state.value = _state.value.copy(
                    isLoading = false,
                    characters = response.results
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
