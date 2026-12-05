package com.example.poketrainer.ui.screens.splash // Ajusta al paquete real de tu proyecto

data class SplashUiState(
    val isLoading: Boolean = true,
    val destination: SplashDestination? = null
)

enum class SplashDestination {
    HOME,
    LOGIN
}