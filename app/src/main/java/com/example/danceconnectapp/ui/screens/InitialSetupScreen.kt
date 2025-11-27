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
import com.example.danceconnectapp.data.DanceStyles // 🔥 Importamos la lista de estilos
import com.example.danceconnectapp.data.repository.AuthRepository
import com.example.danceconnectapp.viewmodel.SetupViewModel
import com.example.danceconnectapp.viewmodel.factory.SetupViewModelFactory
import kotlinx.coroutines.launch

@Composable
fun InitialSetupScreen(
    onSetupComplete: () -> Unit,
    authRepository: AuthRepository,
    // Aquí iría el ViewModel o las funciones de API
) {
    // 0: Pedir Username, 1: Pedir Estilos
    var currentStep by remember { mutableStateOf(0) }

    var tempUsername by remember { mutableStateOf("") }
    var tempSelectedStyles by remember { mutableStateOf(emptyList<String>()) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // 1. Crear la Factory usando el repositorio pasado
    val factory = remember { SetupViewModelFactory(authRepository) }

    // 2. Usar la Factory para obtener el ViewModel
    val viewModel: SetupViewModel = viewModel(factory = factory)

    // 🔥🔥🔥 CAMBIO 1: Observar estados de carga y error 🔥🔥🔥
    val isLoading by viewModel.isLoading.collectAsState()
    val setupError by viewModel.setupError.collectAsState()

    // Mostrar Snackbar si hay un error del backend
    LaunchedEffect(setupError) {
        setupError?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError() // Limpiar el error después de mostrar
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        // Usamos un color de fondo limpio y simple
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 32.dp, vertical = 24.dp), // Padding lateral
            horizontalAlignment = Alignment.CenterHorizontally,
            // Aseguramos que el contenido esté centrado verticalmente si hay espacio
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // --- Encabezado ---
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (currentStep == 0) "👋 ¡Bienvenido/a a DanceConnect!" else "Elige tus Estilos Favoritos",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground, // Texto negro
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = if (currentStep == 0) "Para empezar, elige un nombre de usuario único." else "Selecciona **al menos 2 estilos** que te encanten para personalizar tu feed.",
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 32.dp)
                )
            }

            // --- Contenido Central (Con peso para ocupar el espacio) ---
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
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
                                // Aquí iría la verificación de unicidad del username
                                currentStep = 1
                            }
                        }
                    )
                    1 -> StylesSetup(
                        allStyles = DanceStyles.all, // 🔥 Usamos la lista importada
                        selectedStyles = tempSelectedStyles,
                        onStyleToggle = { style ->
                            tempSelectedStyles = if (tempSelectedStyles.contains(style)) {
                                tempSelectedStyles.filter { it != style }
                            } else {
                                tempSelectedStyles + style
                            }
                        }
                    )
                }
            }

            // --- Botón de Navegación Inferior ---
            if (currentStep == 0) {
                Button(
                    onClick = {
                        // Reutilizamos la lógica del botón Siguiente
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
                    enabled = tempUsername.length >= 3 // Habilitado
                ) {
                    Text("Siguiente", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            } else if (currentStep == 1) {
                Button(
                    // 🔥 LÓGICA DE FINALIZACIÓN
                    onClick = {
                        if (tempSelectedStyles.size < 2) {
                            scope.launch {
                                snackbarHostState.showSnackbar("Debes seleccionar al menos 2 estilos.")
                            }
                        } else {
                            // 🔥 LLAMAR AL VIEWMODEL PARA GUARDAR Y COMPLETAR EL SETUP
                            viewModel.completeSetup(
                                username = tempUsername,
                                favoriteStyles = tempSelectedStyles,
                                onSuccess = onSetupComplete // Si el ViewModel tiene éxito, llama al callback
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    // Deshabilitar si no cumple los requisitos o si está cargando
                    enabled = tempSelectedStyles.size >= 2 && !isLoading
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
    onNext: () -> Unit // Aunque el botón se maneja arriba, mantenemos onNext por si acaso
) {
    OutlinedTextField(
        value = currentUsername,
        onValueChange = onUsernameChange,
        label = { Text("Nombre de Usuario") },
        placeholder = { Text("ej. BailarinPro123") },
        singleLine = true,
        // 🔥 Requisito: Campo en negritas (usando fontWeight en el estilo del texto)
        textStyle = LocalTextStyle.current.copy(
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground // Texto negro
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp)
    )
    // El botón de 'Siguiente' se movió a InitialSetupScreen para un layout limpio con 'weight'
}

// --- Componente: Seleccionar Estilos ---
@Composable
fun StylesSetup(
    allStyles: List<String>,
    selectedStyles: List<String>,
    onStyleToggle: (String) -> Unit,
    modifier: Modifier = Modifier // Recibe el peso del padre
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(allStyles) { style ->
            val isSelected = selectedStyles.contains(style)

            // Usamos Surface para un toque más minimalista que Card
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.9f) else MaterialTheme.colorScheme.surfaceContainerHigh, // Fondo gris claro/azul pálido
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .height(56.dp)
                    .padding(vertical = 4.dp)
                    .clickable { onStyleToggle(style) }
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
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface, // Texto negro cuando no está seleccionado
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