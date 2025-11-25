package com.example.danceconnectapp.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items // ¡Esta es la crucial!
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.rememberAsyncImagePainter
import com.example.danceconnectapp.data.DanceStyles
import com.example.danceconnectapp.ui.theme.DividerColor
import com.example.danceconnectapp.ui.theme.SecondaryTextColor
import com.yalantis.ucrop.UCrop
import java.io.File
// 🔥 CAMBIO IMPORTANTE: Usamos java.util.Date en lugar de java.sql.Date
import java.util.Date
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class AspectRatioOption(val label: String, val x: Float, val y: Float) {
    SQUARE("1:1", 1f, 1f),
    STANDARD("3:4", 3f, 4f),
    WIDE("9:16", 9f, 16f),
    FREE("Libre", 0f, 0f) // 0f indica modo libre
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddClassScreen(
    onDismiss: () -> Unit,
    onClassCreated: (DanceClass) -> Unit
) {
    // 1. Estados de control del flujo
    // 🔥 CAMBIO: Eliminamos el paso CROP_IMAGE, vamos directo a FILL_DETAILS
    var currentStep by remember { mutableStateOf(ClassCreationStep.SELECT_IMAGE) }

    BackHandler {
        if (currentStep == ClassCreationStep.FILL_DETAILS) {
            currentStep = ClassCreationStep.SELECT_IMAGE
        } else {
            onDismiss()
        }
    }

    // 2. Estados de datos
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val imagePlaceholder = "https://picsum.photos/400/300"

    var title by remember { mutableStateOf("") }
    var style by remember { mutableStateOf(DanceStyles.all.firstOrNull() ?: "") }
    var difficulty by remember { mutableStateOf("") }
    var instructor by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var spotifyUrl by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf<Date?>(null) }

    val allStyleOptions = DanceStyles.all
    val allDifficultyOptions = listOf("Principiante", "Intermedio", "Avanzado", "MasterClass")

    // Lógica del DatePicker (Igual que antes)
    val dateDialogState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    showDatePicker = false
                    dateDialogState.selectedDateMillis?.let { millis ->
                        selectedDate = Date(millis + TimeUnit.HOURS.toMillis(12))
                    }
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") } }
        ) { DatePicker(state = dateDialogState) }
    }

    val handleSave = fun() {
        if (title.isBlank() || style.isBlank() || difficulty.isBlank() || selectedDate == null) return
        val backendDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dateString = backendDateFormat.format(selectedDate!!)

        val newClass = DanceClass(
            id = "",
            title = title,
            style = style,
            difficulty = difficulty,
            date = dateString,
            imageUrl = selectedImageUri?.toString() ?: imagePlaceholder,
            instructorName = instructor.ifBlank { "Instructor Desconocido" },
            description = description.ifBlank { "Descripción pendiente." },
            spotifyPlaylistUrl = spotifyUrl.ifBlank { null }
        )
        onClassCreated(newClass)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = if (currentStep == ClassCreationStep.SELECT_IMAGE) "1. Seleccionar Foto" else "2. Detalles")
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (currentStep == ClassCreationStep.FILL_DETAILS) currentStep = ClassCreationStep.SELECT_IMAGE else onDismiss()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF0F0F0)
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Spacer(modifier = Modifier.height(16.dp))

            when (currentStep) {
                ClassCreationStep.SELECT_IMAGE -> {
                    ImageSelectionAndCropStep(
                        initialImageUri = selectedImageUri,
                        onImageReady = { uri ->
                            // 🔥 Al terminar de recortar, guardamos la URI y vamos a detalles
                            selectedImageUri = uri
                            currentStep = ClassCreationStep.FILL_DETAILS
                        },
                        onBack = onDismiss
                    )
                }
                // ELIMINADO: ClassCreationStep.CROP_IMAGE
                ClassCreationStep.FILL_DETAILS -> {
                    DetailsFormStep(
                        // 🔥 CAMBIO: Pasamos la URI de la imagen seleccionada
                        imageUri = selectedImageUri,
                        title = title, onTitleChange = { title = it },
                        style = style, onStyleChange = { style = it }, styleOptions = allStyleOptions,
                        difficulty = difficulty, onDifficultyChange = { difficulty = it }, difficultyOptions = allDifficultyOptions,
                        instructor = instructor, onInstructorChange = { instructor = it },
                        description = description, onDescriptionChange = { description = it },
                        spotifyUrl = spotifyUrl, onSpotifyUrlChange = { spotifyUrl = it },
                        selectedDate = selectedDate,
                        onDateClick = { showDatePicker = true },
                        onSave = handleSave,
                        onBack = { currentStep = ClassCreationStep.SELECT_IMAGE }
                    )
                }
                else -> {} // Por seguridad
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageSelectionAndCropStep(
    onImageReady: (Uri) -> Unit, // Callback cuando ya está recortada
    onBack: () -> Unit,
    initialImageUri: Uri? = null
) {
    val context = LocalContext.current
    var currentDisplayUri by remember { mutableStateOf(initialImageUri) }

    // 1. Launcher de uCrop (El segundo paso automático)
    val cropLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == -1 && result.data != null) { // RESULT_OK
            val resultUri = UCrop.getOutput(result.data!!)
            resultUri?.let {
                currentDisplayUri = it
                onImageReady(it) // 🔥 ¡Listo! Pasamos al siguiente paso del formulario
            }
        }
        // Si el usuario cancela el recorte, simplemente nos quedamos en la pantalla de selección
    }

    // 2. Launcher de Galería (El primer paso)
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { sourceUri: Uri? ->
        sourceUri?.let { uri ->
            // 🔥 TRUCO: En lugar de guardar la URI y mostrarla, lanzamos uCrop INMEDIATAMENTE
            val destinationFileName = "cropped_${System.currentTimeMillis()}.jpg"
            val destinationUri = getTempUri(context, destinationFileName)

            val options = UCrop.Options().apply {
                // 1. Color de la Barra donde dice "Edit Photo" (Tu café elegante)
                setToolbarColor(ElegantBrown.toArgb())

                // 🔥 2. EL TRUCO DEL MARGEN SUPERIOR:
                // En lugar de ponerla café, la ponemos del color de fondo o Negro.
                // Esto crea una franja visual arriba que separa el Toolbar del borde físico.
                // Si usas AppBackground (gris claro), asegúrate que se vea bien, si no usa Color.Black.toArgb()
                setStatusBarColor(Color.Black.toArgb())

                // Color del texto y botones de la Toolbar (Blanco para contraste)
                setToolbarWidgetColor(WhiteCard.toArgb())

                // Color de los controles activos (el texto naranja por defecto, ahora será café)
                setActiveControlsWidgetColor(ElegantBrown.toArgb())

                // Color de fondo del editor (usamos tu AppBackground)
                setRootViewBackgroundColor(AppBackground.toArgb())
                // 🔥 CONFIGURACIÓN CLAVE PARA "LIBRE POR DEFECTO" + OPCIONES
                setFreeStyleCropEnabled(true) // Permite mover los bordes libremente

                // Agregamos los botones de formato en la barra inferior de uCrop nativo
                setAspectRatioOptions(
                    0, // Índice seleccionado por defecto (0 = el primero de la lista, o Libre si freestyle es true)
                    com.yalantis.ucrop.model.AspectRatio("Libre", 0f, 0f), // Opción Libre (uCrop la ignora si freestyle es true, pero sirve de etiqueta)
                    com.yalantis.ucrop.model.AspectRatio("1:1", 1f, 1f),
                    com.yalantis.ucrop.model.AspectRatio("3:4", 3f, 4f),
                    com.yalantis.ucrop.model.AspectRatio("9:16", 9f, 16f)
                )
            }

            // Iniciamos uCrop sin .withAspectRatio() fijo para respetar el FreeStyle
            val uCropIntent = UCrop.of(uri, destinationUri)
                .withMaxResultSize(1080, 1080)
                .withOptions(options)
                .getIntent(context)

            cropLauncher.launch(uCropIntent)
        }
    }

    // --- INTERFAZ UI (Solo botón de galería y preview) ---
    Column(
        modifier = Modifier.fillMaxSize().background(AppBackground).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Tarjeta de Previsualización
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .padding(vertical = 16.dp)
                .clickable { galleryLauncher.launch("image/*") }, // Click en la carta abre galería también
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                val imagePainter = rememberAsyncImagePainter(
                    model = currentDisplayUri ?: "https://via.placeholder.com/600x400.png?text=Toca+para+seleccionar"
                )

                Image(
                    painter = imagePainter,
                    contentDescription = "Imagen seleccionada",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                if (currentDisplayUri == null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                        Text("Toca para agregar foto", color = Color.Gray)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botón Principal
        Button(
            onClick = { galleryLauncher.launch("image/*") },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4E342E)), // Tu color ElegantBrown
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Seleccionar de Galería")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (currentDisplayUri != null) {
            TextButton(onClick = {
                // Opción de re-recortar la misma imagen si el usuario quiere corregir
                // (Lanzamos cropLauncher de nuevo con la misma URI)
                // Nota: Esto requiere guardar la 'originalUri' separada si quieres re-editar la original.
                // Por simplicidad, aquí solo reabre la galería.
                galleryLauncher.launch("image/*")
            }) {
                Text("Cambiar Imagen", color = Color.Gray)
            }
        }
    }
}

// ... (ImageSelectionStep y ImageCropStep se quedan IGUAL, no los copio para ahorrar espacio) ...
// --- 1. PASO DE SELECCIÓN DE IMAGEN (VERSION MODERNA Y FUNCIONAL) ---
// REEMPLAZAMOS ImageSelectionStep CON EL CÓDIGO DE SelectImageScreen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageSelectionStep(
    onImageSelected: (Uri) -> Unit,
    onBack: () -> Unit,
    initialImageUri: Uri? = null
) {
    // Estado para la imagen actual
    var currentImageUri by remember { mutableStateOf(initialImageUri) }

    // Launcher de Galería
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            currentImageUri = it
            onImageSelected(it) // Llama al callback para avanzar al siguiente paso
        }
    }

    // --- DATOS MOCK: Simulando imágenes de galería ---
    val mockGalleryUris = getMockGalleryUris()

    // Se elimina el Scaffold para que se integre en la columna principal
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp) // Añadimos el padding aquí
    ) {

        // --- VISOR DE IMAGEN SELECCIONADA (Moderno) ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .padding(vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = WhiteCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize().clickable { imagePickerLauncher.launch("image/*") }, contentAlignment = Alignment.Center) {

                val imagePainter = rememberAsyncImagePainter(
                    model = currentImageUri ?: "https://via.placeholder.com/600x400.png?text=Preview+Clase"
                )

                Image(
                    painter = imagePainter,
                    contentDescription = "Imagen seleccionada para la clase",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                )

                if (currentImageUri == null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.AddAPhoto,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Toca el área o el botón para seleccionar una foto", color = Color.Gray)
                    }
                }
            }
        }

        // --- BOTÓN DE GALERÍA ---
        MinimalistActionButton(
            text = "Abrir Galería",
            icon = Icons.Default.PhotoLibrary,
            onClick = { imagePickerLauncher.launch("image/*") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            backgroundColor = ElegantBrown
        )

        Divider(color = Color.LightGray.copy(alpha = 0.5f))

        // --- GALERÍA / SUGERENCIAS (MOCK) ---
        Text(
            "Imágenes sugeridas:",
            fontWeight = FontWeight.Bold,
            color = ElegantBrown,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp) // Limita altura para scroll si es necesario
        ) {
            items(mockGalleryUris) { uri ->
                Image(
                    painter = rememberAsyncImagePainter(uri),
                    contentDescription = "Imagen de la galería",
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            currentImageUri = uri
                            onImageSelected(uri) // Selecciona y avanza
                        },
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

// --- FUNCIÓN DE UTILIDAD PARA SIMULAR URIs DE GALERÍA ---
@Composable
private fun getMockGalleryUris(): List<Uri> {
    // Usamos el Context para obtener un recurso y simular una Uri local
    val context = LocalContext.current
    return remember(Unit) {
        listOf(
            Uri.parse("android.resource://${context.packageName}/drawable/sample_image1"),
            Uri.parse("android.resource://${context.packageName}/drawable/sample_image2"),
            Uri.parse("android.resource://${context.packageName}/drawable/sample_image3"),
            Uri.parse("android.resource://${context.packageName}/drawable/sample_image4"),
            Uri.parse("android.resource://${context.packageName}/drawable/sample_image5"),
            Uri.parse("android.resource://${context.packageName}/drawable/sample_image6"),
            // Podrías añadir más aquí
        )
    }
    // NOTA: Para que esto funcione en tu Preview, DEBES tener recursos llamados 'sample_imageX' en tu carpeta 'res/drawable'.
}

// --- COMPONENTE DE BOTÓN REUTILIZABLE MINIMALISTA ---
@Composable
fun MinimalistActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.primary,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
        enabled = enabled
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, fontWeight = FontWeight.Bold)
    }
}


@Preview(showBackground = true)
@Composable
fun SelectImageScreenPreview() {
    ImageSelectionStep(
        onImageSelected = {},
        onBack = {},
        // Simular una URI ya seleccionada
        initialImageUri = Uri.parse("https://via.placeholder.com/600x400.png?text=Clase+Inicial")
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsFormStep(
    // 🔥 NUEVO: Recibimos la URI de la imagen para mostrarla
    imageUri: Uri?,
    title: String, onTitleChange: (String) -> Unit,
    style: String, onStyleChange: (String) -> Unit, styleOptions: List<String>,
    difficulty: String, onDifficultyChange: (String) -> Unit, difficultyOptions: List<String>,
    instructor: String, onInstructorChange: (String) -> Unit,
    description: String, onDescriptionChange: (String) -> Unit,
    spotifyUrl: String, onSpotifyUrlChange: (String) -> Unit,
    selectedDate: Date?,
    onDateClick: () -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    var expandedStyle by remember { mutableStateOf(false) }
    var expandedDifficulty by remember { mutableStateOf(false) }
    val dateFormatter = remember { SimpleDateFormat("EEEE, dd MMM yyyy", Locale("es", "ES")) }
    val dateText = remember(selectedDate) { selectedDate?.let { dateFormatter.format(it) } ?: "Seleccionar Fecha del Evento" }
    val uriHandler = LocalUriHandler.current

    // 🔥 DEFINICIÓN REVISADA Y EXPLÍCITA DE COLORES MINIMALISTAS
    val minimalistColors = TextFieldDefaults.colors(
        // Background de los campos (lo quieres blanco)
        focusedContainerColor = WhiteCard,
        unfocusedContainerColor = WhiteCard,
        disabledContainerColor = WhiteCard,

        // Colores del texto que se escribe
        focusedTextColor = Color.Black,
        unfocusedTextColor = Color.Black,

        // Indicador (la línea inferior)
        focusedIndicatorColor = ElegantBrown, // Línea inferior cuando está enfocado
        unfocusedIndicatorColor = DividerColor, // Línea inferior suave

        // Cursor y etiquetas (labels)
        cursorColor = ElegantBrown,
        focusedLabelColor = ElegantBrown,
        unfocusedLabelColor = SecondaryTextColor,

        // Los iconos que aparecen si los usaras (trailing/leading icons)
        focusedTrailingIconColor = ElegantBrown,
        unfocusedTrailingIconColor = SecondaryTextColor,
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .heightIn(min = 700.dp) // Altura mínima para asegurar el espacio
    ) {

        // --- 1. IMAGEN EDITADA ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            val imagePainter = rememberAsyncImagePainter(
                model = imageUri ?: "https://via.placeholder.com/600x400.png?text=Previsualizacion"
            )
            Image(
                painter = imagePainter,
                contentDescription = "Imagen final de la clase",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // --- 2. TÍTULO ---
        TextField(
            value = title, onValueChange = { if (it.length <= 30) onTitleChange(it) },
            label = { Text("Título de la Clase (Máx 30)") }, singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            colors = minimalistColors,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )
        Divider(color = DividerColor, modifier = Modifier.padding(bottom = 16.dp))


        // --- 3. DESCRIPCIÓN ---
        TextField(
            value = description, onValueChange = onDescriptionChange,
            label = { Text("Descripción de la Clase") }, minLines = 3, maxLines = 5,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = minimalistColors
        )

        // --- 4. OPCIONES RESTANTES ---

        // Dropdown Estilo (con estilo minimalista)
        ExposedDropdownMenuBox(
            expanded = expandedStyle,
            onExpandedChange = { expandedStyle = !expandedStyle },
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            TextField(
                readOnly = true, value = style, onValueChange = { },
                label = { Text("Estilo de Danza") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStyle) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                colors = minimalistColors
            )
            ExposedDropdownMenu(
                expanded = expandedStyle,
                onDismissRequest = { expandedStyle = false },
                modifier = Modifier.background(WhiteCard)
            ) {
                styleOptions.forEach { selectionOption ->
                    DropdownMenuItem(
                        text = { Text(selectionOption) },
                        onClick = { onStyleChange(selectionOption); expandedStyle = false }
                    )
                }
            }
        }

        // Dropdown Dificultad (con estilo minimalista)
        ExposedDropdownMenuBox(
            expanded = expandedDifficulty,
            onExpandedChange = { expandedDifficulty = !expandedDifficulty },
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            TextField(
                readOnly = true, value = difficulty, onValueChange = { },
                label = { Text("Dificultad") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDifficulty) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                colors = minimalistColors
            )
            ExposedDropdownMenu(
                expanded = expandedDifficulty,
                onDismissRequest = { expandedDifficulty = false },
                modifier = Modifier.background(WhiteCard)
            ) {
                difficultyOptions.forEach { selectionOption ->
                    DropdownMenuItem(
                        text = { Text(selectionOption) },
                        onClick = { onDifficultyChange(selectionOption); expandedDifficulty = false }
                    )
                }
            }
        }

        // Instructor
        TextField(
            value = instructor, onValueChange = onInstructorChange,
            label = { Text("Instructor") }, singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            colors = minimalistColors
        )

        // Botón de fecha (estilizado para que parezca un campo de texto moderno)
        Button(
            onClick = onDateClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(bottom = 8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = WhiteCard, // Fondo Blanco
                contentColor = Color.Black // Texto Negro
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp), // Quitamos sombra
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, DividerColor)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = ElegantBrown)
                Spacer(modifier = Modifier.width(8.dp))
                Text(dateText, fontWeight = if (selectedDate != null) FontWeight.SemiBold else FontWeight.Normal)
            }
        }


        // --- 5. SPOTIFY PLAYLIST ---
        Text(
            "Playlist Spotify (URL)",
            style = MaterialTheme.typography.labelMedium,
            color = ElegantBrown,
            modifier = Modifier.padding(top = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = spotifyUrl, onValueChange = onSpotifyUrlChange,
                label = { Text("Pegar URL aquí") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
                modifier = Modifier.weight(1f),
                colors = minimalistColors
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    // Abrir la aplicación Spotify o el sitio web para que el usuario busque
                    uriHandler.openUri("https://open.spotify.com/")
                },
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ElegantBrown)
            ) {
                // Icono musical para Spotify
                Icon(
                    imageVector = Icons.Default.PhotoCamera, // Reemplazar con un ícono de música o Spotify si tienes el recurso
                    contentDescription = "Abrir Spotify",
                    tint = Color.White
                )
            }
        }


        Spacer(modifier = Modifier.height(16.dp))

        // BOTONES DE ACCIÓN
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = onBack,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ElegantBrown),
                border = BorderStroke(1.dp, ElegantBrown)
            ) { Text("Anterior") }

            Button(
                onClick = onSave,
                enabled = title.isNotBlank() && style.isNotBlank() && difficulty.isNotBlank() && selectedDate != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElegantBrown,
                    disabledContainerColor = SecondaryTextColor
                ),
                elevation = ButtonDefaults.buttonElevation(6.dp)
            ) { Text("Publicar Clase", color = Color.White) }
        }
    }
}
// --- FUNCIONES DE UTILIDAD PARA uCROP ---

private fun getTempUri(context: Context, fileName: String): Uri {
    val tempFile = File(context.cacheDir, fileName).apply {
        createNewFile()
        deleteOnExit()
    }
    // Asegúrate de que el autoridad coincida con lo que tienes en AndroidManifest.xml
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", tempFile)
}