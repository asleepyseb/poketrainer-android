package com.example.poketrainer.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                emailError = null,
                generalError = null
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = null,
                generalError = null
            )
        }
    }

    fun onLoginClick() {
        val current = _uiState.value
        val trimmedEmail = current.email.trim()

        val emailErr = when {
            trimmedEmail.isBlank() -> "Ingresa tu correo electrónico"
            !trimmedEmail.contains("@") -> "Ingresa un correo válido"
            else -> null
        }
        val passErr = when {
            current.password.isBlank() -> "Ingresa tu contraseña"
            else -> null
        }

        if (emailErr != null || passErr != null) {
            _uiState.update {
                it.copy(
                    emailError = emailErr,
                    passwordError = passErr,
                    generalError = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    emailError = null,
                    passwordError = null,
                    generalError = null
                )
            }

            // Ajusta el nombre de la función si en tu AuthRepository se llama distinto (ej. signIn)
            when (val result = authRepository.login(trimmedEmail, current.password)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoginSuccess = true
                        )
                    }
                }

                is ApiResult.Error -> {
                    val apiEmailError = result.fieldErrors["email"]?.firstOrNull()
                    val apiPasswordError = result.fieldErrors["password"]?.firstOrNull()
                    val showGeneralMessage = if (result.code == 422 && (apiEmailError != null || apiPasswordError != null)) {
                        null
                    } else {
                        result.message
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            emailError = apiEmailError,
                            passwordError = apiPasswordError,
                            generalError = showGeneralMessage
                        )
                    }
                }
            }
        }
    }

    fun onLoginNavigated() {
        _uiState.update { it.copy(isLoginSuccess = false) }
    }
}