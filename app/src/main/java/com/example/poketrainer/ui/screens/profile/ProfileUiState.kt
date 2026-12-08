
package com.example.poketrainer.ui.screens.profile

import com.example.poketrainer.data.remote.dto.TrainerDto

data class ProfileUiState(
    val trainer: TrainerDto? = null,
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val isEditing: Boolean = false,
    val editName: String = "",
    val editEmail: String = "",
    val editRegion: String = "Kanto",
    val nameError: String? = null,
    val emailError: String? = null,
    val isSaving: Boolean = false,
    val isLoggingOut: Boolean = false,
    val snackbarMessage: String? = null,
    val isLoggedOut: Boolean = false
)