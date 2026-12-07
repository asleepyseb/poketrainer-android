package com.example.poketrainer.ui.screens.trainers

import com.example.poketrainer.data.remote.dto.TrainerDto

data class TrainersUiState(
    val trainers: List<TrainerDto> = emptyList(),
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    val currentPage: Int = 1,
    val lastPage: Int = 1
) {
    val canLoadMore: Boolean
        get() = currentPage < lastPage && !isLoading && !isLoadingMore
}