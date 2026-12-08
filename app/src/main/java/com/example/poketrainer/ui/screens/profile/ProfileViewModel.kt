package com.example.poketrainer.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.dto.UpdateTrainerRequest
import com.example.poketrainer.data.repository.AuthRepository
import com.example.poketrainer.data.repository.TrainerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val tokenManager: TokenManager,
    private val trainerRepository: TrainerRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }

            val trainerId = tokenManager.trainerId.firstOrNull()
            if (trainerId == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadError = "No se encontró una sesión activa"
                    )
                }
                return@launch
            }

            when (val result = trainerRepository.getTrainer(trainerId)) {
                is ApiResult.Success -> {
                    val data = result.data
                    _uiState.update {
                        it.copy(
                            trainer = data,
                            isLoading = false,
                            loadError = null,
                            editName = data.name,
                            editEmail = data.email,
                            editRegion = data.region
                        )
                    }
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadError = result.message
                        )
                    }
                }
            }
        }
    }

    fun onStartEdit() {
        val current = _uiState.value.trainer ?: return
        _uiState.update {
            it.copy(
                isEditing = true,
                editName = current.name,
                editEmail = current.email,
                editRegion = current.region,
                nameError = null,
                emailError = null
            )
        }
    }

    fun onCancelEdit() {
        val current = _uiState.value.trainer
        _uiState.update {
            it.copy(
                isEditing = false,
                editName = current?.name.orEmpty(),
                editEmail = current?.email.orEmpty(),
                editRegion = current?.region ?: "Kanto",
                nameError = null,
                emailError = null
            )
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(editName = value, nameError = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(editEmail = value, emailError = null) }
    }

    fun onRegionChange(value: String) {
        _uiState.update { it.copy(editRegion = value) }
    }

    fun onSaveEdit() {
        val current = _uiState.value
        val trainer = current.trainer ?: return
        if (current.isSaving) return

        val trimmedName = current.editName.trim()
        val trimmedEmail = current.editEmail.trim()

        val nameErr = if (trimmedName.isBlank()) "El nombre es obligatorio" else null
        val emailErr = when {
            trimmedEmail.isBlank() -> "El correo es obligatorio"
            !trimmedEmail.contains("@") -> "Ingresa un correo válido"
            else -> null
        }

        if (nameErr != null || emailErr != null) {
            _uiState.update {
                it.copy(nameError = nameErr, emailError = emailErr)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }

            val body = UpdateTrainerRequest(
                name = trimmedName,
                email = trimmedEmail,
                region = current.editRegion
            )

            when (val result = trainerRepository.updateTrainer(trainer.id, body)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            trainer = result.data,
                            isSaving = false,
                            isEditing = false,
                            snackbarMessage = "Perfil actualizado correctamente"
                        )
                    }
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            nameError = result.fieldErrors["name"]?.firstOrNull(),
                            emailError = result.fieldErrors["email"]?.firstOrNull(),
                            snackbarMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun onLogout() {
        if (_uiState.value.isLoggingOut) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingOut = true) }
            authRepository.logout()
            _uiState.update {
                it.copy(isLoggingOut = false, isLoggedOut = true)
            }
        }
    }

    fun onSnackbarShown() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun onLogoutNavigated() {
        _uiState.update { it.copy(isLoggedOut = false) }
    }
}