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

class TrainerDetailViewModel(
    private val trainerId: Int,
    private val trainerRepository: TrainerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrainerDetailUiState())
    val uiState: StateFlow<TrainerDetailUiState> = _uiState.asStateFlow()

    init {
        loadTrainer()
    }

    fun loadTrainer() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = trainerRepository.getTrainer(trainerId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            trainer = result.data,
                            isLoading = false,
                            errorMessage = null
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
}