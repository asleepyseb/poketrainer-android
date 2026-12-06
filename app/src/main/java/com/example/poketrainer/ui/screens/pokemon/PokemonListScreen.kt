package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.EmptyView
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.PokeTrainerNavigationBar
import com.example.poketrainer.ui.components.PokemonCard
import com.example.poketrainer.ui.navigation.AppKey
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun PokemonListScreen(
    viewModel: PokemonListViewModel,
    currentDestination: AppKey,
    onNavigate: (AppKey) -> Unit,
    onPokemonClick: (Int) -> Unit,
    onAddPokemon: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    PokemonListContent(
        uiState = uiState,
        isLoadingMore = viewModel.isLoadingMore,
        hasMorePages = viewModel.hasMorePages,
        currentDestination = currentDestination,
        onNavigate = onNavigate,
        onRefresh = { viewModel.loadPokemon() },
        onLoadMore = { viewModel.loadMore() },
        onPokemonClick = onPokemonClick,
        onAddPokemon = onAddPokemon,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListContent(
    uiState: UiState<List<PokemonDto>>,
    isLoadingMore: Boolean,
    hasMorePages: Boolean,
    currentDestination: AppKey,
    onNavigate: (AppKey) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onPokemonClick: (Int) -> Unit,
    onAddPokemon: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Pokémon") },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Recargar",
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddPokemon) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Capturar Pokémon",
                )
            }
        },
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
        ) {
            when (val state = uiState) {
                is UiState.Loading -> {
                    LoadingView(message = "Cargando Pokémon...")
                }
                is UiState.Error -> {
                    ErrorView(
                        message = state.message,
                        onRetry = onRefresh,
                    )
                }
                is UiState.Success -> {
                    val pokemones = state.data
                    if (pokemones.isEmpty()) {
                        EmptyView(
                            message = "Aún no tienes Pokémon capturados",
                            actionLabel = "Capturar Pokémon",
                            onAction = onAddPokemon,
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(
                                items = pokemones,
                                key = { it.id },
                            ) { pokemon ->
                                PokemonCard(
                                    pokemon = pokemon,
                                    onClick = { onPokemonClick(pokemon.id) },
                                )
                            }

                            if (hasMorePages) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (isLoadingMore) {
                                            CircularProgressIndicator()
                                        } else {
                                            OutlinedButton(onClick = onLoadMore) {
                                                Text("Cargar más")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PokemonListScreenPreview() {
    val samplePokemon = listOf(
        PokemonDto(
            id = 1,
            userId = 1,
            nombre = "Pikachu",
            tipo = "Eléctrico",
            nivel = 35,
            spriteUrl = null,
        ),
        PokemonDto(
            id = 2,
            userId = 1,
            nombre = "Charizard",
            tipo = "Fuego, Volador",
            nivel = 68,
            spriteUrl = null,
        ),
        PokemonDto(
            id = 3,
            userId = 1,
            nombre = "Bulbasaur",
            tipo = "Planta, Veneno",
            nivel = 15,
            spriteUrl = null,
        ),
    )

    PokeTrainerTheme {
        PokemonListContent(
            uiState = UiState.Success(samplePokemon),
            isLoadingMore = false,
            hasMorePages = true,
            currentDestination = AppKey.PokemonListKey,
            onNavigate = {},
            onRefresh = {},
            onLoadMore = {},
            onPokemonClick = {},
            onAddPokemon = {},
        )
    }
}