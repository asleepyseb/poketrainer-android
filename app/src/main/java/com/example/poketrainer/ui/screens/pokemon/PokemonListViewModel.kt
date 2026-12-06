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

class PokemonListViewModel (
    private val repository: PokemonRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<PokemonDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<PokemonDto>>> = _uiState

    var isLoadingMore by mutableStateOf(false)
        private set

    var hasMorePages by mutableStateOf(false)
        private set

    private val listaActual = mutableListOf<PokemonDto>()
    private var currentPage = 1
    private var lastPage = 1

    init {
        loadPokemon()
        escucharCambios()
    }

    fun loadPokemon() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val result = repository.getMyPokemon(page = 1)
            if(result is ApiResult.Success) {
                currentPage = result.data.meta.currentPage
                lastPage = result.data.meta.lastPage
                listaActual.clear()
                listaActual.addAll(result.data.data)
                hasMorePages = currentPage < lastPage
                _uiState.value = UiState.Success(listaActual.toList())
            } else if (result is ApiResult.Error) {
                _uiState.value = UiState.Error(result.message)
            }
        }
    }

    fun loadMore() {
        if (isLoadingMore || currentPage >= lastPage) return

        viewModelScope.launch {
            isLoadingMore = true
            val result = repository.getMyPokemon(page = currentPage + 1)
            if (result is ApiResult.Success) {
                currentPage = result.data.meta.currentPage
                lastPage = result.data.meta.lastPage
                listaActual.addAll(result.data.data)
                hasMorePages = currentPage < lastPage
                _uiState.value = UiState.Success(listaActual.toList())
            }
            isLoadingMore = false
        }
    }

    //esto es para los cambios en segundo planoi
    fun escucharCambios() {
        viewModelScope.launch {
            repository.changes.collect { change ->
                if (change is PokemonChange.Saved) {
                    loadPokemon()
                } else if (change is PokemonChange.Released) {
                     listaActual.removeAll { it.id == change.id }
                    _uiState.value = UiState.Success(listaActual.toList())
                }
            }
        }
    }
}