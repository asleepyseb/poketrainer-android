package com.example.poketrainer.ui.screens.trainers

import com.example.poketrainer.data.remote.dto.TrainerDto

data class TrainerDetailUiState(
    val trainer: TrainerDto? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)