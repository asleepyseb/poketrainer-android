package com.example.poketrainer.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.RegisterRequest
import com.example.poketrainer.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel (
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update {
            it.copy(name = value, nameError = null, generalError = null)
        }
    }

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(email = value, emailError = null, generalError = null)
        }
    }

    fun onRegionChange(value: String) {
        _uiState.update {
            it.copy(region = value, regionError = null, generalError = null)
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(password = value, passwordError = null, generalError = null)
        }
    }

    fun onPasswordConfirmationChange(value: String) {
        _uiState.update {
            it.copy(passwordConfirmation = value, passwordConfirmationErorr = null, generalError = null)
        }
    }

    fun onRegisterClick() {
        val current = _uiState.value
        val trimmedName = current.name.trim()
        val trimmedEmail = current.email.trim()

        val nameErr = if (trimmedName.isBlank()) "Ingresa tu nombre de entrenador" else null
        val emailErr = when {
            trimmedEmail.isBlank() -> "Ingresa tu correo"
            !trimmedEmail.contains("@") -> "Ingresa un correo valido"
            else -> null
        }

        val passErr = when {
           current.password.isBlank()  -> "Ingrese una contraseña"
            current.password.length < 8 -> "la contraseña debe tener al menos 8 caracteres"
            else -> null
        }

        val confirmErr = when {
            current.passwordConfirmation.isBlank() -> "Confirme su contraseña"
            current.passwordConfirmation != current.password -> "las contraseñas no coinciden"
            else -> null
        }

        if (nameErr != null || emailErr != null || passErr != null || confirmErr != null) {
            _uiState.update {
                it.copy(
                    nameError = nameErr,
                    emailError = emailErr,
                    passwordError = passErr,
                    passwordConfirmationErorr = confirmErr,
                    generalError = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    nameError = null,
                    emailError = null,
                    regionError = null,
                    passwordError = null,
                    passwordConfirmationErorr = null,
                    generalError = null
                )
            }

            val request = RegisterRequest(
                name = trimmedName,
                email = trimmedEmail,
                password = current.password,
                passwordConfirmation = current.passwordConfirmation,
                region = current.region
            )

            when (val result = authRepository.register(request)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, isRegisterSuccess = true)
                    }
                }

                is ApiResult.Error -> {
                    val apiNameError = result.fieldErrors["name"]?.firstOrNull()
                    val apiEmailError = result.fieldErrors["email"]?.firstOrNull()
                    val apiRegionError = result.fieldErrors["region"]?.firstOrNull()
                    val apiPasswordError = result.fieldErrors["password"]?.firstOrNull()
                    val hasFieldErrors = listOf(
                        apiNameError,
                        apiEmailError,
                        apiRegionError,
                        apiPasswordError
                    ).any { it != null }

                    val showGeneralMessage = if ( result.code == 422 && hasFieldErrors) {
                        null
                    } else {
                        result.message
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            nameError = apiNameError,
                            emailError = apiEmailError,
                            regionError = apiRegionError,
                            passwordError = apiPasswordError,
                            generalError = showGeneralMessage
                        )
                    }
                }
            }
        }

        fun onRegisterNavigated() {
            _uiState.update { it.copy(isRegisterSuccess = false) }
        }
    }
}