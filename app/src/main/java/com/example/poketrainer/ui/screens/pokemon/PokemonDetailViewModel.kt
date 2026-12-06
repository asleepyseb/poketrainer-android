package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.repository.PokemonChange
import com.example.poketrainer.data.repository.PokemonRepository
import com.example.poketrainer.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PokemonDetailViewModel(
    private val pokemonId: Int,
    private val repository: PokemonRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<PokemonDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<PokemonDto>> = _uiState

    var isDeleting by mutableStateOf(false)
        private set

    var deleteError by mutableStateOf<String?>(null)
        private set

    init {
        loadPokemon()
        escucharCambios()
    }

    fun loadPokemon() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val result = repository.getPokemon(pokemonId)
            if (result is ApiResult.Success) {
                _uiState.value = UiState.Success(result.data)
            } else if (result is ApiResult.Error) {
                _uiState.value = UiState.Error(result.message)
            }
        }
    }

    fun releasePokemon(onDeleted: () -> Unit) {
        if (isDeleting) return

        viewModelScope.launch {
            isDeleting = true
            deleteError = null
            val result = repository.delete(pokemonId)
            if (result is ApiResult.Success) {
                isDeleting = false
                onDeleted()
            } else if (result is ApiResult.Error) {
                isDeleting = false
                deleteError = result.message
            }
        }
    }

    fun clearDeleteError() {
        deleteError = null
    }

    private fun escucharCambios() {
        viewModelScope.launch {
            repository.changes.collect { change ->
                if (change is PokemonChange.Saved) {
                    loadPokemon()
                }
            }
        }
    }
}