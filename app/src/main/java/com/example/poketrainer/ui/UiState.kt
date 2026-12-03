package com.example.poketrainer.ui

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(
        val nombre: String,
        val isNotFound: Boolean = false,
    ) : UiState<Nothing>
}