package com.example.poketrainer.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.poketrainer.di.AppContainer
import com.example.poketrainer.ui.components.PokeTrainerNavigationBar

@Composable
fun PokeTrainerNavigation(
    container: AppContainer,
    modifier: Modifier = Modifier,
) {
    val navigator = rememberNavigator(startDestination = AppKey.SplashKey)

    NavDisplay(
        backStack = navigator.backStack,
        onBack = { navigator.goBack() },
        modifier = modifier,
        entryProvider = entryProvider {
            entry<AppKey.SplashKey> {
                PlaceholderScreen(title = "Splash")
            }
            entry<AppKey.LoginKey> {
                PlaceholderScreen(title = "Iniciar Sesión")
            }
            entry<AppKey.RegisterKey> {
                PlaceholderScreen(title = "Registro")
            }
            entry<AppKey.PokemonListKey> {
                PlaceholderTabScreen(
                    title = "Mis Pokémon",
                    currentDestination = navigator.currentTopLevel,
                    onNavigate = { navigator.navigateTopLevel(it) },
                )
            }
            entry<AppKey.PokemonDetailKey> { key ->
                PlaceholderScreen(title = "Detalle Pokémon #${key.pokemonId}")
            }
            entry<AppKey.PokemonFormKey> { key ->
                PlaceholderScreen(
                    title = if (key.pokemonId == null) "Capturar Pokémon" else "Editar Pokémon #${key.pokemonId}",
                )
            }
            entry<AppKey.TrainersListKey> {
                PlaceholderTabScreen(
                    title = "Entrenadores",
                    currentDestination = navigator.currentTopLevel,
                    onNavigate = { navigator.navigateTopLevel(it) },
                )
            }
            entry<AppKey.TrainerDetailKey> { key ->
                PlaceholderScreen(title = "Detalle Entrenador #${key.trainerId}")
            }
            entry<AppKey.ProfileKey> {
                PlaceholderTabScreen(
                    title = "Mi Perfil",
                    currentDestination = navigator.currentTopLevel,
                    onNavigate = { navigator.navigateTopLevel(it) },
                )
            }
        },
    )
}

@Composable
private fun PlaceholderScreen(title: String) {
    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = title)
        }
    }
}

@Composable
private fun PlaceholderTabScreen(
    title: String,
    currentDestination: AppKey,
    onNavigate: (AppKey) -> Unit,
) {
    Scaffold(
        bottomBar = {
            PokeTrainerNavigationBar(
                currentDestination = currentDestination,
                onNavigate = onNavigate,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = title)
        }
    }
}