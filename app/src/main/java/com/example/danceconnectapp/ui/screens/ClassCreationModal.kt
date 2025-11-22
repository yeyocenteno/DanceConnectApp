package com.example.danceconnectapp.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp
import java.sql.Date
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.Calendar


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddClassScreen(
    onDismiss: () -> Unit,
    onClassCreated: (DanceClass) -> Unit
) {
    // 1. Estados de control del flujo
    var currentStep by remember { mutableStateOf(ClassCreationStep.SELECT_IMAGE) }

    BackHandler {
        onDismiss()
    }

    // 2. Estados de datos
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val imagePlaceholder = "https://picsum.photos/400/300"

    var title by remember { mutableStateOf("") }
    var style by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf("") }
    var instructor by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var spotifyUrl by remember { mutableStateOf("") }

    // 🔥 CAMBIO 1: Estado para la fecha
    var selectedDate by remember { mutableStateOf<Date?>(null) }
    val context = LocalContext.current

    // Define las opciones para los dropdowns
    val styleOptions = listOf("Hip-Hop", "Salsa", "Ballet", "Jazz", "Contemporáneo")
    val difficultyOptions = listOf("Principiante", "Intermedio", "Avanzado", "MasterClass")

    // Lógica para mostrar el DatePicker
    val dateDialogState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                        // Convertir Long (timestamp) a java.sql.Date
                        dateDialogState.selectedDateMillis?.let { millis ->
                            // Añadimos 12 horas para asegurar que la fecha sea correcta sin zona horaria
                            selectedDate = Date(millis + TimeUnit.HOURS.toMillis(12))
                        }
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = dateDialogState)
        }
    }


    // Función para manejar el guardado y la navegación
    val handleSave = fun() {
        if (title.isBlank() || style.isBlank() || difficulty.isBlank() || selectedDate == null) {
            return
        }
        val newClass = DanceClass(
            id = "TEMP_ID", // TODO: Asegúrate de que DanceClass tenga ID. Usamos un placeholder temporal.
            title = title,
            style = style,
            difficulty = difficulty,
            // 🔥 CAMBIO 3: Incluir la fecha en el objeto
            date = selectedDate!!,
            imageUrl = selectedImageUri?.toString() ?: imagePlaceholder,
            instructorName = instructor.ifBlank { "Instructor Desconocido" },
            description = description.ifBlank { "Descripción pendiente." },
            spotifyPlaylistUrl = spotifyUrl.ifBlank { null }
        )
        onClassCreated(newClass)
    }

    // Función para manejar la navegación hacia atrás en cada paso
    val navigateBack: () -> Unit = {
        when (currentStep) {
            ClassCreationStep.SELECT_IMAGE -> onDismiss()
            ClassCreationStep.CROP_IMAGE -> currentStep = ClassCreationStep.SELECT_IMAGE
            ClassCreationStep.FILL_DETAILS -> currentStep = ClassCreationStep.CROP_IMAGE
        }
    }

    // ⭐️ CAMBIO PRINCIPAL: Usamos Scaffold para la pantalla completa
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (currentStep) {
                            ClassCreationStep.SELECT_IMAGE -> "1. Seleccionar Foto"
                            ClassCreationStep.CROP_IMAGE -> "2. Recortar"
                            ClassCreationStep.FILL_DETAILS -> "3. Detalles"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF0F0F0)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // --- Contenido basado en el paso actual ---
            when (currentStep) {
                ClassCreationStep.SELECT_IMAGE -> {
                    ImageSelectionStep(
                        selectedImageUri = selectedImageUri,
                        onImageSelected = { uri ->
                            selectedImageUri = uri
                            currentStep = ClassCreationStep.CROP_IMAGE
                        }
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }

                ClassCreationStep.CROP_IMAGE -> {
                    ImageCropStep(
                        imageUri = selectedImageUri,
                        onCropComplete = {
                            currentStep = ClassCreationStep.FILL_DETAILS
                        },
                        onBack = { currentStep = ClassCreationStep.SELECT_IMAGE }
                    )
                }

                ClassCreationStep.FILL_DETAILS -> {
                    DetailsFormStep(
                        title = title, onTitleChange = { title = it },
                        style = style, onStyleChange = { style = it }, styleOptions = styleOptions,
                        difficulty = difficulty, onDifficultyChange = { difficulty = it }, difficultyOptions = difficultyOptions,
                        instructor = instructor, onInstructorChange = { instructor = it },
                        description = description, onDescriptionChange = { description = it },
                        spotifyUrl = spotifyUrl, onSpotifyUrlChange = { spotifyUrl = it },
                        // 🔥 Pasamos el estado de la fecha y el callback del selector
                        selectedDate = selectedDate,
                        onDateClick = { showDatePicker = true },
                        onSave = handleSave,
                        onBack = { currentStep = ClassCreationStep.CROP_IMAGE }
                    )
                }
            }
        }
    }
}

// ... (ImageSelectionStep y ImageCropStep se mantienen iguales) ...

@Composable
fun ImageSelectionStep(
    selectedImageUri: Uri?,
    onImageSelected: (Uri) -> Unit
) {
    // Nota: Aquí solo simulamos la acción de abrir la galería.
    val mockUri = remember { Uri.parse("https://picsum.photos/400/300") }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .border(
                    BorderStroke(2.dp, Color.Gray.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp)
                )
                .clip(RoundedCornerShape(16.dp))
                .clickable {
                    onImageSelected(mockUri)
                },
            contentAlignment = Alignment.Center
        ) {
            if (selectedImageUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(selectedImageUri),
                    contentDescription = "Clase seleccionada",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = "Subir Imagen", modifier = Modifier.size(64.dp), tint = ElegantBrown.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Toca para abrir la galería", color = Color.Gray, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { onImageSelected(mockUri) },
            enabled = selectedImageUri != mockUri,
            colors = ButtonDefaults.buttonColors(containerColor = ElegantBrown)
        ) {
            Text("Continuar con esta Imagen")
        }
    }
}

@Composable
fun ImageCropStep(
    imageUri: Uri?,
    onCropComplete: () -> Unit,
    onBack: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFE0E0E0)),
            contentAlignment = Alignment.Center
        ) {
            if (imageUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(imageUri),
                    contentDescription = "Vista previa de recorte",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .border(4.dp, ElegantBrown, RoundedCornerShape(8.dp))
                )
            } else {
                Text("No hay imagen para recortar.", color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(onClick = onBack) {
                Text("Anterior")
            }
            Button(onClick = onCropComplete, colors = ButtonDefaults.buttonColors(containerColor = ElegantBrown)) {
                Text("Confirmar Recorte")
            }
        }
    }
}

// 🔥 CAMBIO EN LA FIRMA DE ESTE COMPOSABLE
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsFormStep(
    title: String, onTitleChange: (String) -> Unit,
    style: String, onStyleChange: (String) -> Unit, styleOptions: List<String>,
    difficulty: String, onDifficultyChange: (String) -> Unit, difficultyOptions: List<String>,
    instructor: String, onInstructorChange: (String) -> Unit,
    description: String, onDescriptionChange: (String) -> Unit,
    spotifyUrl: String, onSpotifyUrlChange: (String) -> Unit,
    // 🔥 NUEVOS PARÁMETROS DE FECHA
    selectedDate: Date?,
    onDateClick: () -> Unit,
    // FIN NUEVOS PARÁMETROS
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    var expandedStyle by remember { mutableStateOf(false) }
    var expandedDifficulty by remember { mutableStateOf(false) }

    // Formato de fecha para mostrar en el botón
    val dateFormatter = remember { SimpleDateFormat("EEEE, dd MMM yyyy", Locale("es", "ES")) }
    val dateText = remember(selectedDate) {
        selectedDate?.let { dateFormatter.format(it) } ?: "Seleccionar Fecha del Evento"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .heightIn(max = 600.dp) // Aumentamos la altura para que quepa el nuevo campo
    ) {

        // ... (Campos Título, Estilo, Dificultad, Instructor se mantienen iguales) ...
        // Campo Título
        OutlinedTextField(
            value = title,
            onValueChange = { if (it.length <= 15) onTitleChange(it) },
            label = { Text("Título (Max 15 caracteres)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )

        // Dropdown Estilo de Danza
        ExposedDropdownMenuBox(
            expanded = expandedStyle,
            onExpandedChange = { expandedStyle = !expandedStyle },
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            OutlinedTextField(
                readOnly = true,
                value = style,
                onValueChange = { },
                label = { Text("Estilo de Danza") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStyle) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expandedStyle, onDismissRequest = { expandedStyle = false }) {
                styleOptions.forEach { selectionOption ->
                    DropdownMenuItem(
                        text = { Text(selectionOption) },
                        onClick = {
                            onStyleChange(selectionOption)
                            expandedStyle = false
                        }
                    )
                }
            }
        }

        // Dropdown Dificultad
        ExposedDropdownMenuBox(
            expanded = expandedDifficulty,
            onExpandedChange = { expandedDifficulty = !expandedDifficulty },
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            OutlinedTextField(
                readOnly = true,
                value = difficulty,
                onValueChange = { },
                label = { Text("Dificultad") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDifficulty) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expandedDifficulty, onDismissRequest = { expandedDifficulty = false }) {
                difficultyOptions.forEach { selectionOption ->
                    DropdownMenuItem(
                        text = { Text(selectionOption) },
                        onClick = {
                            onDifficultyChange(selectionOption)
                            expandedDifficulty = false
                        }
                    )
                }
            }
        }

        // Campo Instructor
        OutlinedTextField(
            value = instructor,
            onValueChange = onInstructorChange,
            label = { Text("¿Quién imparte la clase?") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )

        // 🔥 CAMBIO 2: Campo de Selección de Fecha
        OutlinedButton(
            onClick = onDateClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = if (selectedDate != null) Color.Black else Color.Gray,
                containerColor = Color.White
            ),
            border = BorderStroke(1.dp, Color.LightGray)
        ) {
            Icon(Icons.Filled.CalendarMonth, contentDescription = "Fecha", modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                dateText,
                fontWeight = if (selectedDate != null) FontWeight.SemiBold else FontWeight.Normal
            )
        }

        // Campo Descripción
        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            label = { Text("Descripción General") },
            minLines = 3,
            maxLines = 5,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )

        // Campo Playlist Spotify
        OutlinedTextField(
            value = spotifyUrl,
            onValueChange = onSpotifyUrlChange,
            label = { Text("Enlace Playlist Spotify (opcional)") },
            placeholder = { Text("Ej. spotify.com/playlist/...") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Botones de acción
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(onClick = onBack) {
                Text("Anterior")
            }
            Button(
                onClick = onSave,
                // Deshabilitar si faltan campos obligatorios
                enabled = title.isNotBlank() && style.isNotBlank() && difficulty.isNotBlank() && selectedDate != null,
                colors = ButtonDefaults.buttonColors(containerColor = ElegantBrown)
            ) {
                Text("Publicar Clase")
            }
        }
    }
}