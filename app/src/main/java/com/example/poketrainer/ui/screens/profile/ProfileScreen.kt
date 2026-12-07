package com.example.poketrainer.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.ui.components.ConfirmDialog
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.PokeTrainerNavigationBar
import com.example.poketrainer.ui.navigation.AppKey
import com.example.poketrainer.ui.theme.PokeTrainerTheme

private val PROFILE_REGIONS = listOf(
    "Kanto", "Johto", "Hoenn", "Sinnoh", "Unova", "Kalos", "Alola", "Galar", "Paldea"
)

@Composable
fun ProfileRoute(
    viewModel: ProfileViewModel,
    currentDestination: AppKey,
    onNavigate: (AppKey) -> Unit,
    onLogoutSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            viewModel.onLogoutNavigated()
            onLogoutSuccess()
        }
    }

    ProfileScreen(
        uiState = uiState,
        currentDestination = currentDestination,
        onNavigate = onNavigate,
        onRetry = viewModel::loadProfile,
        onStartEdit = viewModel::onStartEdit,
        onCancelEdit = viewModel::onCancelEdit,
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onRegionChange = viewModel::onRegionChange,
        onSaveEdit = viewModel::onSaveEdit,
        onLogout = viewModel::onLogout,
        onSnackbarShown = viewModel::onSnackbarShown
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    currentDestination: AppKey,
    onNavigate: (AppKey) -> Unit,
    onRetry: () -> Unit,
    onStartEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onRegionChange: (String) -> Unit,
    onSaveEdit: () -> Unit,
    onLogout: () -> Unit,
    onSnackbarShown: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onSnackbarShown()
        }
    }

    if (showLogoutDialog) {
        ConfirmDialog(
            title = "Cerrar sesión",
            message = "¿Seguro que deseas salir de tu cuenta de entrenador?",
            confirmText = "Salir",
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil") },
                actions = {
                    if (uiState.trainer != null && !uiState.isEditing) {
                        IconButton(onClick = onStartEdit) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar perfil"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            PokeTrainerNavigationBar(
                currentDestination = currentDestination,
                onNavigate = onNavigate
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> {
                    LoadingView(message = "Cargando perfil...")
                }

                uiState.loadError != null || uiState.trainer == null -> {
                    ErrorView(
                        message = uiState.loadError ?: "Error al cargar perfil",
                        onRetry = onRetry
                    )
                }

                else -> {
                    val trainer = uiState.trainer
                    val pokemonTotal = trainer.pokemonCount ?: trainer.pokemon?.size ?: 0

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = trainer.name.take(1).uppercase(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }

                                Text(
                                    text = trainer.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Región ${trainer.region}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (uiState.isEditing) "Editar información" else "Datos de cuenta",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                if (uiState.isEditing) {
                                    OutlinedTextField(
                                        value = uiState.editName,
                                        onValueChange = onNameChange,
                                        label = { Text("Nombre") },
                                        singleLine = true,
                                        enabled = !uiState.isSaving,
                                        isError = uiState.nameError != null,
                                        supportingText = {
                                            uiState.nameError?.let { Text(it) }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = uiState.editEmail,
                                        onValueChange = onEmailChange,
                                        label = { Text("Correo electrónico") },
                                        singleLine = true,
                                        enabled = !uiState.isSaving,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                        isError = uiState.emailError != null,
                                        supportingText = {
                                            uiState.emailError?.let { Text(it) }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Text(
                                        text = "Región",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        PROFILE_REGIONS.forEach { region ->
                                            val selected = uiState.editRegion == region
                                            FilterChip(
                                                selected = selected,
                                                enabled = !uiState.isSaving,
                                                onClick = { onRegionChange(region) },
                                                label = { Text(region) },
                                                leadingIcon = if (selected) {
                                                    {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                } else null
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = onCancelEdit,
                                            enabled = !uiState.isSaving,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Cancelar")
                                        }
                                        Button(
                                            onClick = onSaveEdit,
                                            enabled = !uiState.isSaving,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            if (uiState.isSaving) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(18.dp),
                                                    strokeWidth = 2.dp
                                                )
                                            } else {
                                                Text("Guardar")
                                            }
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Correo",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = trainer.email,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    HorizontalDivider()
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Pokémon capturados",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "$pokemonTotal",
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        OutlinedButton(
                            onClick = { showLogoutDialog = true },
                            enabled = !uiState.isLoggingOut && !uiState.isSaving,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            if (uiState.isLoggingOut) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(if (uiState.isLoggingOut) "Cerrando sesión..." else "Cerrar sesión")
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    PokeTrainerTheme {
        ProfileScreen(
            uiState = ProfileUiState(
                isLoading = false,
                trainer = TrainerDto(
                    id = 1,
                    name = "Ash Ketchum",
                    email = "ash@poketrainer.com",
                    region = "Kanto",
                    pokemonCount = 6
                )
            ),
            currentDestination = AppKey.ProfileKey,
            onNavigate = {},
            onRetry = {},
            onStartEdit = {},
            onCancelEdit = {},
            onNameChange = {},
            onEmailChange = {},
            onRegionChange = {},
            onSaveEdit = {},
            onLogout = {},
            onSnackbarShown = {}
        )
    }
}