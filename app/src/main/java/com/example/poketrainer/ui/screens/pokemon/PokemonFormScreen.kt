package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.theme.PokeTrainerTheme

private val POKEMON_TYPES = listOf(
    "Normal", "Fuego", "Agua", "Planta", "Eléctrico", "Hielo",
    "Lucha", "Veneno", "Tierra", "Volador", "Psíquico", "Bicho",
    "Roca", "Fantasma", "Dragón", "Siniestro", "Acero", "Hada"
)

@Composable
fun PokemonFormScreen(
    viewModel: PokemonFormViewModel,
    onBack: () -> Unit
) {
    PokemonFormContent(
        isEditMode = viewModel.isEditMode,
        nombre = viewModel.nombre,
        selectedTipos = viewModel.selectedTipos,
        nivel = viewModel.nivel,
        nombreError = viewModel.nombreError,
        tipoError = viewModel.tipoError,
        nivelError = viewModel.nivelError,
        isLoadingInitial = viewModel.isLoadingInitial,
        loadError = viewModel.loadError,
        isSaving = viewModel.isSaving,
        errorMessage = viewModel.errorMessage,
        onBack = onBack,
        onRetryLoad = { viewModel.loadPokemon() },
        onNombreChange = { viewModel.onNombreChange(it) },
        onNivelChange = { viewModel.onNivelChange(it) },
        onToggleTipo = { viewModel.toggleTipo(it) },
        onSaveClick = { viewModel.savePokemon(onSaved = onBack) },
        onErrorShown = { viewModel.clearErrorMessage() }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PokemonFormContent(
    isEditMode: Boolean,
    nombre: String,
    selectedTipos: List<String>,
    nivel: String,
    nombreError: String?,
    tipoError: String?,
    nivelError: String?,
    isLoadingInitial: Boolean,
    loadError: String?,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onRetryLoad: () -> Unit,
    onNombreChange: (String) -> Unit,
    onNivelChange: (String) -> Unit,
    onToggleTipo: (String) -> Unit,
    onSaveClick: () -> Unit,
    onErrorShown: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            snackbarHostState.showSnackbar(errorMessage)
            onErrorShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (isEditMode) "Editar Pokémon" else "Capturar Pokémon")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isLoadingInitial) {
                LoadingView(message = "Cargando Pokémon...")
            } else if (loadError != null) {
                ErrorView(
                    message = loadError,
                    onRetry = onRetryLoad
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = onNombreChange,
                        label = { Text("Nombre del Pokémon") },
                        placeholder = { Text("Ej. Pikachu") },
                        singleLine = true,
                        isError = nombreError != null,
                        supportingText = {
                            if (nombreError != null) {
                                Text(nombreError)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = nivel,
                        onValueChange = onNivelChange,
                        label = { Text("Nivel (1 - 100)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = nivelError != null,
                        supportingText = {
                            if (nivelError != null) {
                                Text(nivelError)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Tipo (selecciona 1 o 2)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            POKEMON_TYPES.forEach { tipo ->
                                val isSelected = selectedTipos.contains(tipo)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onToggleTipo(tipo) },
                                    label = { Text(tipo) },
                                    leadingIcon = if (isSelected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else {
                                        null
                                    }
                                )
                            }
                        }

                        if (tipoError != null) {
                            Text(
                                text = tipoError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = onSaveClick,
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = if (isSaving) {
                                "Guardando..."
                            } else if (isEditMode) {
                                "Guardar cambios"
                            } else {
                                "Capturar Pokémon"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PokemonFormScreenPreview() {
    PokeTrainerTheme {
        PokemonFormContent(
            isEditMode = false,
            nombre = "Gengar",
            selectedTipos = listOf("Fantasma", "Veneno"),
            nivel = "42",
            nombreError = null,
            tipoError = null,
            nivelError = null,
            isLoadingInitial = false,
            loadError = null,
            isSaving = false,
            errorMessage = null,
            onBack = {},
            onRetryLoad = {},
            onNombreChange = {},
            onNivelChange = {},
            onToggleTipo = {},
            onSaveClick = {},
            onErrorShown = {}
        )
    }
}