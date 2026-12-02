package com.example.poketrainer.data.repository

import com.example.poketrainer.data.remote.PokeApiService
import com.example.poketrainer.data.remote.dto.UpdateTrainerRequest
import com.example.poketrainer.data.safeApiCall

class TrainerRepository(private val api: PokeApiService) {
    suspend fun getTrainers(page: Int = 1) = safeApiCall { api.getTrainers(page) }
    suspend fun getTrainer(id: Int) = safeApiCall { api.getTrainer(id).data }
    suspend fun updateTrainer(id: Int, body: UpdateTrainerRequest) =
        safeApiCall { api.updateTrainer(id, body).data }
    suspend fun deleteTrainer(id: Int) = safeApiCall { api.deleteTrainer(id) }
}