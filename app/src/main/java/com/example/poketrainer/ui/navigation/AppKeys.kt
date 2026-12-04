package com.example.poketrainer.ui.navigation

import androidx.navigation3.runtime.NavKey

sealed interface AppKey : NavKey {
    data object SplashKey : AppKey
    data object LoginKey : AppKey
    data object RegisterKey : AppKey
    data object PokemonListKey : AppKey
    data class PokemonDetailKey(val pokemonId : Int) : AppKey
    data class PokemonFormKey(val pokemonId: Int? = null) : AppKey
    data object TrainersListKey : AppKey
    data class TrainerDetailKey(val trainerId : Int) : AppKey
    data object ProfileKey : AppKey
}