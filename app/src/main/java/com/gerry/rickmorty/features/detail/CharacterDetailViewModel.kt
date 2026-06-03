package com.gerry.rickmorty.features.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gerry.rickmorty.data.Character
import com.gerry.rickmorty.data.Location
import com.gerry.rickmorty.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CharacterDetailState(
    val isLoading: Boolean = false,
    val character: Character? = null,
    val location: Location? = null,
    val error: String? = null
)

sealed class CharacterDetailIntent {
    data class LoadDetails(val characterId: Int) : CharacterDetailIntent()
}

class CharacterDetailViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val _state = MutableStateFlow(CharacterDetailState())
    val state: StateFlow<CharacterDetailState> = _state.asStateFlow()
    val characterId: StateFlow<Int?> = savedStateHandle.getStateFlow("characterId", null)

    init {
        characterId.value?.let {
            handleIntent(CharacterDetailIntent.LoadDetails(it))
        }
    }

    fun handleIntent(intent: CharacterDetailIntent) {
        when (intent) {
            is CharacterDetailIntent.LoadDetails -> fetchDetails(intent.characterId)
        }
    }

    private fun fetchDetails(characterId: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val character = RetrofitClient.api.getCharacter(characterId)
                _state.value = _state.value.copy(character = character)

                if (character.location.url.isNotEmpty()) {
                    val location = RetrofitClient.api.getLocation(character.location.url)
                    _state.value = _state.value.copy(
                        isLoading = false,
                        location = location
                    )
                } else {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = "Location information not available"
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unknown error"
                )
            }
        }
    }
}
