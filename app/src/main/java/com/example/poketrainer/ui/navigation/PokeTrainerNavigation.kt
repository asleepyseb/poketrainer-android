package com.example.poketrainer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.poketrainer.di.AppContainer
import com.example.poketrainer.ui.screens.auth.LoginRoute
import com.example.poketrainer.ui.screens.auth.LoginViewModel
import com.example.poketrainer.ui.screens.auth.RegisterRoute
import com.example.poketrainer.ui.screens.auth.RegisterViewModel
import com.example.poketrainer.ui.screens.pokemon.PokemonDetailScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonDetailViewModel
import com.example.poketrainer.ui.screens.pokemon.PokemonFormScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonFormViewModel
import com.example.poketrainer.ui.screens.pokemon.PokemonListScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonListViewModel
import com.example.poketrainer.ui.screens.profile.ProfileRoute
import com.example.poketrainer.ui.screens.profile.ProfileViewModel
import com.example.poketrainer.ui.screens.splash.SplashRoute
import com.example.poketrainer.ui.screens.splash.SplashViewModel
import com.example.poketrainer.ui.screens.trainers.TrainerDetailRoute
import com.example.poketrainer.ui.screens.trainers.TrainerDetailViewModel
import com.example.poketrainer.ui.screens.trainers.TrainersListRoute
import com.example.poketrainer.ui.screens.trainers.TrainersViewModel
import kotlinx.coroutines.flow.firstOrNull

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
                val viewModel: SplashViewModel = viewModel {
                    SplashViewModel(
                        hasSavedToken = { !container.tokenManager.token.firstOrNull().isNullOrBlank() }
                    )
                }
                SplashRoute(
                    viewModel = viewModel,
                    onNavigateToHome = { navigator.replaceRoot(AppKey.PokemonListKey) },
                    onNavigateToLogin = { navigator.replaceRoot(AppKey.LoginKey) }
                )
            }
            entry<AppKey.LoginKey> {
                val viewModel: LoginViewModel = viewModel {
                    LoginViewModel(container.authRepository)
                }
                LoginRoute(
                    viewModel = viewModel,
                    onLoginSuccess = { navigator.replaceRoot(AppKey.PokemonListKey) },
                    onNavigateToRegister = { navigator.navigateTo(AppKey.RegisterKey) }
                )
            }
            entry<AppKey.RegisterKey> {
                val viewModel: RegisterViewModel = viewModel {
                    RegisterViewModel(container.authRepository)
                }
                RegisterRoute(
                    viewModel = viewModel,
                    onRegisterSuccess = { navigator.replaceRoot(AppKey.PokemonListKey) },
                    onNavigateToLogin = { navigator.goBack() }
                )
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
                val viewModel: TrainersViewModel = viewModel {
                    TrainersViewModel(container.trainerRepository)
                }
                TrainersListRoute(
                    viewModel = viewModel,
                    currentDestination = navigator.currentTopLevel,
                    onNavigate = { navigator.navigateTopLevel(it) },
                    onTrainerClick = { id -> navigator.navigateTo(AppKey.TrainerDetailKey(id)) }
                )
            }
            entry<AppKey.TrainerDetailKey> { key ->
                val viewModel: TrainerDetailViewModel = viewModel(key = "trainer_${key.trainerId}") {
                    TrainerDetailViewModel(key.trainerId, container.trainerRepository)
                }
                TrainerDetailRoute(
                    viewModel = viewModel,
                    onBack = { navigator.goBack() }
                )
            }
            entry<AppKey.ProfileKey> {
                val viewModel: ProfileViewModel = viewModel {
                    ProfileViewModel(
                        tokenManager = container.tokenManager,
                        trainerRepository = container.trainerRepository,
                        authRepository = container.authRepository
                    )
                }
                ProfileRoute(
                    viewModel = viewModel,
                    currentDestination = navigator.currentTopLevel,
                    onNavigate = { navigator.navigateTopLevel(it) },
                    onLogoutSuccess = { navigator.replaceRoot(AppKey.LoginKey) }
                )
            }
        }
    )
}