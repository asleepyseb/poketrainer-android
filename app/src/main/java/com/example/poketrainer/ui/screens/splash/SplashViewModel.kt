package com.example.poketrainer.ui.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SplashViewModel(
    private val hasSavedToken: suspend () -> Boolean
) : ViewModel() {

    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            delay(500) // Breve pausa visual opcional para que se aprecie el Splash
            val loggedIn = try {
                hasSavedToken()
            } catch (_: Exception) {
                false
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    destination = if (loggedIn) SplashDestination.HOME else SplashDestination.LOGIN
                )
            }
        }
    }
}