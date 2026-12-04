package com.example.danceconnectapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.danceconnectapp.data.ArtDisciplines
import com.example.danceconnectapp.data.repository.AuthRepository
import com.example.danceconnectapp.viewmodel.SetupViewModel
import com.example.danceconnectapp.viewmodel.factory.SetupViewModelFactory
import kotlinx.coroutines.launch

private const val MAX_INITIAL_DISCIPLINES = 2

@Composable
fun InitialSetupScreen(
    onSetupComplete: () -> Unit,
    authRepository: AuthRepository,
) {
    // 0: Pedir Username, 1: Pedir Disciplinas Favoritas (hasta 2)
    var currentStep by remember { mutableStateOf(0) }

    var tempUsername by remember { mutableStateOf("") }
    var tempSelectedDisciplines by remember { mutableStateOf(emptyList<String>()) }

    val allDisciplines = remember { ArtDisciplines.all.map { it.name } }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val factory = remember { SetupViewModelFactory(authRepository) }
    val viewModel: SetupViewModel = viewModel(factory = factory)

    val isLoading by viewModel.isLoading.collectAsState()
    val setupError by viewModel.setupError.collectAsState()

    LaunchedEffect(setupError) {
        setupError?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // --- Encabezado ---
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (currentStep == 0) {
                        "👋 ¡Bienvenido/a a DanceConnect!"
                    } else {
                        "Elige tus Disciplinas (${tempSelectedDisciplines.size}/$MAX_INITIAL_DISCIPLINES)"
                    },
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = if (currentStep == 0) {
                        "Para empezar, elige un nombre de usuario único."
                    } else {
                        "Selecciona hasta 2 disciplinas que te encanten para personalizar tu pestaña \"Para ti\"."
                    },
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }

            // --- Contenido Central ---
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (currentStep) {
                    0 -> UsernameSetup(
                        currentUsername = tempUsername,
                        onUsernameChange = { tempUsername = it },
                        onNext = {
                            if (tempUsername.isBlank() || tempUsername.length < 3) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("El username debe tener al menos 3 caracteres.")
                                }
                            } else {
                                currentStep = 1
                            }
                        }
                    )
                    1 -> StylesSetup(
                        allStyles = allDisciplines,
                        selectedStyles = tempSelectedDisciplines,
                        onStyleToggle = { discipline ->
                            tempSelectedDisciplines = when {
                                tempSelectedDisciplines.contains(discipline) ->
                                    tempSelectedDisciplines.filter { it != discipline }
                                tempSelectedDisciplines.size < MAX_INITIAL_DISCIPLINES ->
                                    tempSelectedDisciplines + discipline
                                else -> tempSelectedDisciplines
                            }
                        }
                    )
                }
            }

            // --- Botón de Navegación Inferior ---
            if (currentStep == 0) {
                Button(
                    onClick = {
                        if (tempUsername.isBlank() || tempUsername.length < 3) {
                            scope.launch {
                                snackbarHostState.showSnackbar("El username debe tener al menos 3 caracteres.")
                            }
                        } else {
                            currentStep = 1
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = tempUsername.length >= 3
                ) {
                    Text("Siguiente", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            } else if (currentStep == 1) {
                Button(
                    onClick = {
                        if (tempSelectedDisciplines.isEmpty()) {
                            scope.launch {
                                snackbarHostState.showSnackbar("Elige al menos 1 disciplina (máximo 2).")
                            }
                        } else {
                            viewModel.completeSetup(
                                username = tempUsername,
                                favoriteStyles = tempSelectedDisciplines.take(MAX_INITIAL_DISCIPLINES),
                                onSuccess = onSetupComplete
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = tempSelectedDisciplines.isNotEmpty() && !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text("Finalizar Configuración", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

// --- Componente: Ingresar Username ---
@Composable
fun UsernameSetup(
    currentUsername: String,
    onUsernameChange: (String) -> Unit,
    onNext: () -> Unit
) {
    OutlinedTextField(
        value = currentUsername,
        onValueChange = onUsernameChange,
        label = { Text("Nombre de Usuario") },
        placeholder = { Text("ej. BailarinPro123") },
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp)
    )
}

// --- Componente: Seleccionar Disciplinas (hasta 2) ---
@Composable
fun StylesSetup(
    allStyles: List<String>,
    selectedStyles: List<String>,
    onStyleToggle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(allStyles) { style ->
            val isSelected = selectedStyles.contains(style)
            val canSelect = isSelected || selectedStyles.size < MAX_INITIAL_DISCIPLINES

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .height(56.dp)
                    .padding(vertical = 4.dp)
                    .clickable(enabled = canSelect) { onStyleToggle(style) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = style,
                        color = when {
                            isSelected -> MaterialTheme.colorScheme.onPrimary
                            canSelect -> MaterialTheme.colorScheme.onSurface
                            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        },
                        fontWeight = FontWeight.Medium,
                        fontSize = 17.sp
                    )
                    if (isSelected) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Seleccionado",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}