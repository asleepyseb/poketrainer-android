package com.example.poketrainer.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

enum class TopLevelDestination (
    val key : AppKey,
    val label : String,
    val icon: ImageVector,
) {
    POKEMON(
        key = AppKey.PokemonListKey,
        label = "Pokemon",
        icon = Icons.Default.Star,
    ),
    TRAINERS(
        key= AppKey.TrainersListKey,
        label = "Entrenadores",
        icon = Icons.Default.Person,
    ),
    PROFILE(
        key = AppKey.ProfileKey,
        label = "Perfil usuario",
        icon = Icons.Default.AccountCircle,
    ),

}