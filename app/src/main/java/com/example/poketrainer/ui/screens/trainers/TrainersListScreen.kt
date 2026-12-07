package com.example.poketrainer.ui.screens.trainers

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.PokeTrainerNavigationBar
import com.example.poketrainer.ui.navigation.AppKey
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun TrainersListRoute(
    viewModel: TrainersViewModel,
    currentDestination: AppKey,
    onNavigate: (AppKey) -> Unit,
    onTrainerClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrainersListScreen(
        uiState = uiState,
        currentDestination = currentDestination,
        onNavigate = onNavigate,
        onRetry = viewModel::loadTrainers,
        onLoadMore = viewModel::loadNextPage,
        onTrainerClick = onTrainerClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainersListScreen(
    uiState: TrainersUiState,
    currentDestination: AppKey,
    onNavigate: (AppKey) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onTrainerClick: (Int) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Entrenadores") }
            )
        },
        bottomBar = {
            PokeTrainerNavigationBar(
                currentDestination = currentDestination,
                onNavigate = onNavigate
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> {
                    LoadingView(message = "Cargando entrenadores...")
                }

                uiState.errorMessage != null && uiState.trainers.isEmpty() -> {
                    ErrorView(
                        message = uiState.errorMessage,
                        onRetry = onRetry
                    )
                }

                uiState.trainers.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay entrenadores registrados",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = uiState.trainers,
                            key = { it.id }
                        ) { trainer ->
                            TrainerCard(
                                trainer = trainer,
                                onClick = { onTrainerClick(trainer.id) }
                            )
                        }

                        if (uiState.canLoadMore || uiState.isLoadingMore) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (uiState.isLoadingMore) {
                                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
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

@Composable
private fun TrainerCard(
    trainer: TrainerDto,
    onClick: () -> Unit
) {
    val count = trainer.pokemonCount ?: trainer.pokemon?.size ?: 0

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = trainer.name.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = trainer.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Región ${trainer.region}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "$count Pokémon",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TrainersListScreenPreview() {
    PokeTrainerTheme {
        TrainersListScreen(
            uiState = TrainersUiState(
                isLoading = false,
                trainers = listOf(
                    TrainerDto(1, "Ash Ketchum", "ash@poke.com", "Kanto", pokemonCount = 6),
                    TrainerDto(2, "Cynthia", "cynthia@poke.com", "Sinnoh", pokemonCount = 6)
                )
            ),
            currentDestination = AppKey.TrainersListKey,
            onNavigate = {},
            onRetry = {},
            onLoadMore = {},
            onTrainerClick = {}
        )
    }
}