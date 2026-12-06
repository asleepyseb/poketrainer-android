package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.StorePokemonRequest
import com.example.poketrainer.data.remote.dto.UpdatePokemonRequest
import com.example.poketrainer.data.repository.PokemonRepository
import kotlinx.coroutines.launch

//este es para subir y editar a la vez un pokemon
class PokemonFormViewModel(
    private val pokemonId: Int?,
    private val repository: PokemonRepository
) : ViewModel() {

    val isEditMode = pokemonId != null

    var nombre by mutableStateOf("")
        private set

    var selectedTipos by mutableStateOf<List<String>>(emptyList())
        private set

    var nivel by mutableStateOf("1")
        private set

    var nombreError by mutableStateOf<String?>(null)
        private set

    var tipoError by mutableStateOf<String?>(null)
        private set

    var nivelError by mutableStateOf<String?>(null)
        private set

    var isLoadingInitial by mutableStateOf(pokemonId != null)
        private set

    var loadError by mutableStateOf<String?>(null)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        if (pokemonId != null) {
            loadPokemon()
        }
    }

    fun loadPokemon() {
        val id = pokemonId ?: return
        viewModelScope.launch {
            isLoadingInitial = true
            loadError = null
            val result = repository.getPokemon(id)
            if (result is ApiResult.Success) {
                nombre = result.data.nombre
                selectedTipos = result.data.tipos
                nivel = result.data.nivel.toString()
            } else if (result is ApiResult.Error) {
                loadError = result.message
            }
            isLoadingInitial = false
        }
    }

    fun onNombreChange(nuevoNombre: String) {
        nombre = nuevoNombre
        nombreError = null
    }

    fun onNivelChange(nuevoNivel: String) {
        nivel = nuevoNivel.filter { it.isDigit() }
        nivelError = null
    }

    fun toggleTipo(tipo: String) {
        selectedTipos = if (selectedTipos.contains(tipo)) {
            selectedTipos - tipo
        } else if (selectedTipos.size < 2) {
            selectedTipos + tipo
        } else {
            selectedTipos
        }
        tipoError = null
    }

    fun savePokemon(onSaved: () -> Unit) {
        if (isSaving) return

        val nombreLimpio = nombre.trim()
        val nivelNumero = nivel.toIntOrNull()

        if (nombreLimpio.isEmpty()) {
            nombreError = "El nombre es obligatorio"
        }
        if (selectedTipos.isEmpty()) {
            tipoError = "Selecciona al menos un tipo"
        }
        if (nivelNumero == null || nivelNumero !in 1..100) {
            nivelError = "El nivel debe estar entre 1 y 100"
        }

        if (nombreError != null || tipoError != null || nivelError != null || nivelNumero == null) {
            return
        }

        viewModelScope.launch {
            isSaving = true
            errorMessage = null
            val tipoTexto = selectedTipos.joinToString(", ")

            val result = if (pokemonId == null) {
                repository.create(
                    StorePokemonRequest(
                        nombre = nombreLimpio,
                        tipo = tipoTexto,
                        nivel = nivelNumero
                    )
                )
            } else {
                repository.update(
                    id = pokemonId,
                    body = UpdatePokemonRequest(
                        nombre = nombreLimpio,
                        tipo = tipoTexto,
                        nivel = nivelNumero
                    )
                )
            }

            isSaving = false
            if (result is ApiResult.Success) {
                onSaved()
            } else if (result is ApiResult.Error) {
                errorMessage = result.message
                nombreError = result.fieldErrors["nombre"]?.firstOrNull()
                tipoError = result.fieldErrors["tipo"]?.firstOrNull()
                nivelError = result.fieldErrors["nivel"]?.firstOrNull()
            }
        }
    }

    fun clearErrorMessage() {
        errorMessage = null
    }
}