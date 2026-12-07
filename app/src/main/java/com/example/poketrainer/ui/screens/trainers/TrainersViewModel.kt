package com.example.poketrainer.ui.screens.trainers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.repository.TrainerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TrainersViewModel(
    private val trainerRepository: TrainerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrainersUiState())
    val uiState: StateFlow<TrainersUiState> = _uiState.asStateFlow()

    init {
        loadTrainers()
    }

    fun loadTrainers() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            when (val result = trainerRepository.getTrainers(page = 1)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            trainers = result.data.data,
                            isLoading = false,
                            errorMessage = null,
                            currentPage = result.data.meta.currentPage,
                            lastPage = result.data.meta.lastPage
                        )
                    }
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun loadNextPage() {
        val current = _uiState.value
        if (!current.canLoadMore) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }

            val nextPage = current.currentPage + 1
            when (val result = trainerRepository.getTrainers(page = nextPage)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            trainers = it.trainers + result.data.data,
                            isLoadingMore = false,
                            currentPage = result.data.meta.currentPage,
                            lastPage = result.data.meta.lastPage
                        )
                    }
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isLoadingMore = false)
                    }
                }
            }
        }
    }
}