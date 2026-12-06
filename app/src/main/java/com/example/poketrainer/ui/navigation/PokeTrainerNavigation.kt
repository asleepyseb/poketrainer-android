package com.example.poketrainer.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.poketrainer.di.AppContainer
import com.example.poketrainer.ui.components.PokeTrainerNavigationBar
import com.example.poketrainer.ui.screens.pokemon.PokemonDetailScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonDetailViewModel
import com.example.poketrainer.ui.screens.pokemon.PokemonFormScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonFormViewModel
import com.example.poketrainer.ui.screens.pokemon.PokemonListScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonListViewModel

@Composable
fun PokeTrainerNavigation(
    container: AppContainer,
    modifier: Modifier = Modifier
) {
    val navigator = rememberNavigator(startDestination = AppKey.SplashKey)

    NavDisplay(
        backStack = navigator.backStack,
        onBack = { navigator.goBack() },
        modifier = modifier,
        entryProvider = entryProvider {
            entry<AppKey.SplashKey> {
                TempScreen("Splash")
            }
            entry<AppKey.LoginKey> {
                TempScreen("Iniciar Sesión")
            }
            entry<AppKey.RegisterKey> {
                TempScreen("Registro")
            }
            entry<AppKey.PokemonListKey> {
                val viewModel: PokemonListViewModel = viewModel {
                    PokemonListViewModel(container.pokemonRepository)
                }
                PokemonListScreen(
                    viewModel = viewModel,
                    currentDestination = navigator.currentTopLevel,
                    onNavigate = { navigator.navigateTopLevel(it) },
                    onPokemonClick = { id -> navigator.navigateTo(AppKey.PokemonDetailKey(id)) },
                    onAddPokemon = { navigator.navigateTo(AppKey.PokemonFormKey()) }
                )
            }
            entry<AppKey.PokemonDetailKey> { key ->
                val viewModel: PokemonDetailViewModel = viewModel(key = "detail_${key.pokemonId}") {
                    PokemonDetailViewModel(key.pokemonId, container.pokemonRepository)
                }
                PokemonDetailScreen(
                    viewModel = viewModel,
                    onBack = { navigator.goBack() },
                    onEditClick = { navigator.navigateTo(AppKey.PokemonFormKey(key.pokemonId)) }
                )
            }
            entry<AppKey.PokemonFormKey> { key ->
                val viewModel: PokemonFormViewModel = viewModel(key = "form_${key.pokemonId ?: "new"}") {
                    PokemonFormViewModel(key.pokemonId, container.pokemonRepository)
                }
                PokemonFormScreen(
                    viewModel = viewModel,
                    onBack = { navigator.goBack() }
                )
            }
            entry<AppKey.TrainersListKey> {
                TempScreen(
                    title = "Entrenadores",
                    currentDestination = navigator.currentTopLevel,
                    onNavigate = { navigator.navigateTopLevel(it) }
                )
            }
            entry<AppKey.TrainerDetailKey> { key ->
                TempScreen("Detalle Entrenador #${key.trainerId}")
            }
            entry<AppKey.ProfileKey> {
                TempScreen(
                    title = "Mi Perfil",
                    currentDestination = navigator.currentTopLevel,
                    onNavigate = { navigator.navigateTopLevel(it) }
                )
            }
        }
    )
}

@Composable
private fun TempScreen(
    title: String,
    currentDestination: AppKey? = null,
    onNavigate: ((AppKey) -> Unit)? = null
) {
    Scaffold(
        bottomBar = {
            if (currentDestination != null && onNavigate != null) {
                PokeTrainerNavigationBar(
                    currentDestination = currentDestination,
                    onNavigate = onNavigate
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Text(text = title)
        }
    }
}