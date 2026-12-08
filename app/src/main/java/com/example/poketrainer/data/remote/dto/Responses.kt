package com.example.poketrainer.data.remote.dto

data class DataResponse<T>(val data: T)

data class PageResponse<T>(val data: List<T>, val meta: PageMeta)

data class TrainerDto(
    val id: Int,
    val name: String,
    val email: String,
    val region: String,
    val pokemonCount: Int? = null,
    val pokemon: List<PokemonDto>? = null,
    val createdAt: String? = null,
)

data class PokemonDto(
    val id: Int,
    val userId: Int,
    val nombre: String,
    val tipo: String,
    val nivel: Int,
    val spriteUrl: String?,
    val trainer: TrainerDto? = null,
    val createdAt: String? = null,
){
    val tipos: List<String>
        get() = tipo.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

data class AuthResponse(
    val trainer: TrainerDto,
    val accessToken: String,
    val tokenType: String,
)

data class PageMeta(
    val currentPage: Int,
    val lastPage: Int,
    val total: Int,
)

data class MessageResponse(val message: String)

data class ApiErrorResponse(
    val message: String,
    val errors: Map<String, List<String>>? = null,
)