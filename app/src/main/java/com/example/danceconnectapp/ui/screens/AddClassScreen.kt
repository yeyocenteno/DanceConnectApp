package com.example.danceconnectapp.ui.screens

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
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
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.rememberAsyncImagePainter
import com.example.danceconnectapp.data.ArtDisciplines
import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.ui.theme.AlmostBlack
import com.example.danceconnectapp.ui.theme.AppBackground
import com.example.danceconnectapp.ui.theme.DividerColor
import com.example.danceconnectapp.ui.theme.ElegantBrown
import com.example.danceconnectapp.ui.theme.SecondaryTextColor
import com.example.danceconnectapp.ui.theme.SpotifyGreen
import com.example.danceconnectapp.ui.theme.WhiteCard
import com.yalantis.ucrop.UCrop
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class AspectRatioOption(val label: String, val x: Float, val y: Float) {
    SQUARE("1:1", 1f, 1f),
    STANDARD("3:4", 3f, 4f),
    WIDE("9:16", 9f, 16f),
    FREE("Libre", 0f, 0f) // 0f indica modo libre
}

private fun formatTimeMinutes(hour: Int, minute: Int): String =
    String.format(Locale.US, "%02d:%02d", hour, minute)

private fun timeToMinutes(hhMm: String?): Int? {
    if (hhMm.isNullOrBlank()) return null
    val parts = hhMm.split(":")
    if (parts.size != 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    return h * 60 + m
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddClassScreen(
    onDismiss: () -> Unit,
    onClassCreated: (DanceClass) -> Unit
) {
    // 1. Estados de control del flujo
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
    // Disciplina obligatoria y subdisciplina opcional
    var selectedDiscipline by remember { mutableStateOf(ArtDisciplines.all.firstOrNull()?.name ?: "") }
    var selectedSubdiscipline by remember { mutableStateOf<String?>(null) }

    var difficulty by remember { mutableStateOf("") }
    var instructor by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var spotifyUrl by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf<Date?>(null) }

    // Horario opcional (en configuración avanzada): solo inicio o inicio y fin
    var startTime by remember { mutableStateOf<String?>(null) }
    var endTime by remember { mutableStateOf<String?>(null) }

    var locationName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var capacity by remember { mutableStateOf("30") }
    var price by remember { mutableStateOf("100.00") }
    var currency by remember { mutableStateOf("MXN") }

    // 🔥 MOCK DATA temporal para el publicador (debe venir del usuario logueado)
    val mockPublisherId = "user_12345"
    val mockPublisherUsername = "@tu_usuario_actual"
    val mockPublisherImageUrl = "https://picsum.photos/50/50?random=1"

    val allDisciplineOptions = remember { ArtDisciplines.all.map { it.name } }
    val currentDisciplineObj = remember(selectedDiscipline) {
        ArtDisciplines.findByName(selectedDiscipline)
    }
    val subdisciplineOptions = remember(currentDisciplineObj) {
        currentDisciplineObj?.subdisciplines.orEmpty()
    }
    val allDifficultyOptions = listOf(
        "Principiante",
        "Intermedio",
        "Avanzado",
        "MasterClass",
        "Nivel Abierto",
        "Showcase / Evento",
        "No aplica"
    )

    // Validación de horario: solo aplica si se indica hora de fin
    val isTimeRangeValid = remember(startTime, endTime) {
        val startMin = timeToMinutes(startTime)
        val endMin = timeToMinutes(endTime)
        if (endMin != null && startMin != null) {
            endMin >= startMin
        } else {
            true
        }
    }

    // DatePicker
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

    // TimePickers para hora de inicio y hora de fin (opcionales)
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    if (showStartTimePicker) {
        val initialParts = startTime?.split(":")
        val startState = rememberTimePickerState(
            initialHour = initialParts?.getOrNull(0)?.toIntOrNull() ?: 18,
            initialMinute = initialParts?.getOrNull(1)?.toIntOrNull() ?: 0,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showStartTimePicker = false },
            title = { Text("Hora de inicio (opcional)") },
            text = { TimePicker(state = startState) },
            confirmButton = {
                TextButton(onClick = {
                    startTime = formatTimeMinutes(startState.hour, startState.minute)
                    showStartTimePicker = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showStartTimePicker = false }) { Text("Cancelar") }
            }
        )
    }

    if (showEndTimePicker) {
        val initialParts = (endTime ?: startTime)?.split(":")
        val endState = rememberTimePickerState(
            initialHour = initialParts?.getOrNull(0)?.toIntOrNull() ?: 20,
            initialMinute = initialParts?.getOrNull(1)?.toIntOrNull() ?: 0,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showEndTimePicker = false },
            title = { Text("Hora de fin (opcional)") },
            text = { TimePicker(state = endState) },
            confirmButton = {
                TextButton(onClick = {
                    endTime = formatTimeMinutes(endState.hour, endState.minute)
                    showEndTimePicker = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showEndTimePicker = false }) { Text("Cancelar") }
            }
        )
    }

    val handleSave = fun() {
        Log.d("AddClass", "Click en Publicar Clase detectado.")
        if (
            title.isBlank() ||
            selectedDiscipline.isBlank() ||
            difficulty.isBlank() ||
            selectedDate == null ||
            !isTimeRangeValid
        ) {
            Log.e("AddClass", "VALIDACIÓN FALLIDA. Revisa campos obligatorios o rango horario.")
            return
        }
        Log.d("AddClass", "Validación OK. Enviando clase...")

        val backendDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dateString = backendDateFormat.format(selectedDate!!)
        val publishDateString = backendDateFormat.format(Date())

        val resolvedStyle = selectedSubdiscipline ?: selectedDiscipline

        val newClass = DanceClass(
            id = "",
            title = title,
            style = resolvedStyle,
            difficulty = difficulty,
            date = dateString,
            imageUrl = selectedImageUri?.toString() ?: imagePlaceholder,

            // 🔥 CAMPOS DEL PUBLICADOR (Usando Mocks temporales)
            publisherId = mockPublisherId,
            publisherUsername = mockPublisherUsername,
            publisherImageUrl = mockPublisherImageUrl,

            // --- CAMPOS DE DETALLE EXISTENTES ---
            instructorName = instructor.ifBlank { "Instructor Desconocido" },
            description = description.ifBlank { "Descripción pendiente." },
            spotifyPlaylistUrl = spotifyUrl.ifBlank { null },
            publishDate = publishDateString,

            // 💡 CAMPOS ADICIONALES IMPORTANTES
            time = startTime ?: "",
            location = locationName,
            address = address,
            capacity = capacity.toIntOrNull() ?: 30,
            price = price.toDoubleOrNull() ?: 0.0,
            currency = currency,

            // 🎨 DISCIPLINA, SUBDISCIPLINA Y HORARIO OPCIONAL
            discipline = selectedDiscipline,
            subdiscipline = selectedSubdiscipline,
            startTime = startTime,
            endTime = endTime,

            currentAttendees = 0,
            isAvailable = true,
            totalFavorites = 0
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
        containerColor = Color.White
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Spacer(modifier = Modifier.height(16.dp))

            when (currentStep) {
                ClassCreationStep.SELECT_IMAGE -> {
                    ImageSelectionAndCropStep(
                        initialImageUri = selectedImageUri,
                        onImageReady = { uri ->
                            selectedImageUri = uri
                            currentStep = ClassCreationStep.FILL_DETAILS
                        },
                        onBack = onDismiss
                    )
                }

                ClassCreationStep.FILL_DETAILS -> {
                    DetailsFormStep(
                        imageUri = selectedImageUri,
                        title = title,
                        onTitleChange = { title = it },
                        discipline = selectedDiscipline,
                        onDisciplineChange = { newDisc ->
                            selectedDiscipline = newDisc
                            selectedSubdiscipline = null
                        },
                        disciplineOptions = allDisciplineOptions,
                        subdiscipline = selectedSubdiscipline,
                        onSubdisciplineChange = { selectedSubdiscipline = it },
                        subdisciplineOptions = subdisciplineOptions,
                        difficulty = difficulty,
                        onDifficultyChange = { difficulty = it },
                        difficultyOptions = allDifficultyOptions,
                        instructor = instructor,
                        onInstructorChange = { instructor = it },
                        description = description,
                        onDescriptionChange = { description = it },
                        spotifyUrl = spotifyUrl,
                        onSpotifyUrlChange = { spotifyUrl = it },
                        selectedDate = selectedDate,
                        onDateClick = { showDatePicker = true },
                        onSave = handleSave,
                        onBack = { currentStep = ClassCreationStep.SELECT_IMAGE },
                        startTime = startTime,
                        endTime = endTime,
                        isTimeRangeValid = isTimeRangeValid,
                        onStartTimeClick = { showStartTimePicker = true },
                        onEndTimeClick = { showEndTimePicker = true },
                        onClearTimeClick = {
                            startTime = null
                            endTime = null
                        },
                        locationName = locationName,
                        onLocationNameChange = { locationName = it },
                        address = address,
                        onAddressChange = { address = it },
                        capacity = capacity,
                        onCapacityChange = { capacity = it },
                        price = price,
                        onPriceChange = { price = it },
                        currency = currency,
                        onCurrencyChange = { currency = it }
                    )
                }

                else -> {}
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageSelectionAndCropStep(
    onImageReady: (Uri) -> Unit,
    onBack: () -> Unit,
    initialImageUri: Uri? = null
) {
    val context = LocalContext.current
    var currentDisplayUri by remember { mutableStateOf(initialImageUri) }

    val cropLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == -1 && result.data != null) {
            val resultUri = UCrop.getOutput(result.data!!)
            resultUri?.let {
                currentDisplayUri = it
                onImageReady(it)
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { sourceUri: Uri? ->
        sourceUri?.let { uri ->
            val destinationFileName = "cropped_${System.currentTimeMillis()}.jpg"
            val destinationUri = getTempUri(context, destinationFileName)

            val options = UCrop.Options().apply {
                setToolbarColor(ElegantBrown.toArgb())
                setStatusBarColor(Color.Black.toArgb())
                setToolbarWidgetColor(WhiteCard.toArgb())
                setActiveControlsWidgetColor(ElegantBrown.toArgb())
                setRootViewBackgroundColor(AppBackground.toArgb())
                setFreeStyleCropEnabled(true)
                setAspectRatioOptions(
                    0,
                    com.yalantis.ucrop.model.AspectRatio("Libre", 0f, 0f),
                    com.yalantis.ucrop.model.AspectRatio("1:1", 1f, 1f),
                    com.yalantis.ucrop.model.AspectRatio("3:4", 3f, 4f),
                    com.yalantis.ucrop.model.AspectRatio("9:16", 9f, 16f)
                )
            }

            val uCropIntent = UCrop.of(uri, destinationUri)
                .withMaxResultSize(1080, 1080)
                .withOptions(options)
                .getIntent(context)

            cropLauncher.launch(uCropIntent)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(AppBackground).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .padding(vertical = 16.dp)
                .clickable { galleryLauncher.launch("image/*") },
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

        Button(
            onClick = { galleryLauncher.launch("image/*") },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4E342E)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Seleccionar de Galería")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (currentDisplayUri != null) {
            TextButton(onClick = { galleryLauncher.launch("image/*") }) {
                Text("Cambiar Imagen", color = Color.Gray)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageSelectionStep(
    onImageSelected: (Uri) -> Unit,
    onBack: () -> Unit,
    initialImageUri: Uri? = null
) {
    var currentImageUri by remember { mutableStateOf(initialImageUri) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            currentImageUri = it
            onImageSelected(it)
        }
    }

    val mockGalleryUris = getMockGalleryUris()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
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
            modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp)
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
                            onImageSelected(uri)
                        },
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

@Composable
private fun getMockGalleryUris(): List<Uri> {
    val context = LocalContext.current
    return remember(Unit) {
        listOf(
            Uri.parse("android.resource://${context.packageName}/drawable/sample_image1"),
            Uri.parse("android.resource://${context.packageName}/drawable/sample_image2"),
            Uri.parse("android.resource://${context.packageName}/drawable/sample_image3"),
            Uri.parse("android.resource://${context.packageName}/drawable/sample_image4"),
            Uri.parse("android.resource://${context.packageName}/drawable/sample_image5"),
            Uri.parse("android.resource://${context.packageName}/drawable/sample_image6"),
        )
    }
}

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
        initialImageUri = Uri.parse("https://via.placeholder.com/600x400.png?text=Clase+Inicial")
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsFormStep(
    imageUri: Uri?,
    title: String,
    onTitleChange: (String) -> Unit,
    discipline: String,
    onDisciplineChange: (String) -> Unit,
    disciplineOptions: List<String>,
    subdiscipline: String?,
    onSubdisciplineChange: (String?) -> Unit,
    subdisciplineOptions: List<String>,
    difficulty: String,
    onDifficultyChange: (String) -> Unit,
    difficultyOptions: List<String>,
    instructor: String,
    onInstructorChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    spotifyUrl: String,
    onSpotifyUrlChange: (String) -> Unit,
    selectedDate: Date?,
    onDateClick: () -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    startTime: String?,
    endTime: String?,
    isTimeRangeValid: Boolean,
    onStartTimeClick: () -> Unit,
    onEndTimeClick: () -> Unit,
    onClearTimeClick: () -> Unit,
    locationName: String,
    onLocationNameChange: (String) -> Unit,
    address: String,
    onAddressChange: (String) -> Unit,
    capacity: String,
    onCapacityChange: (String) -> Unit,
    price: String,
    onPriceChange: (String) -> Unit,
    currency: String,
    onCurrencyChange: (String) -> Unit
) {
    var expandedDiscipline by remember { mutableStateOf(false) }
    var expandedDifficulty by remember { mutableStateOf(false) }
    val dateFormatter = remember { SimpleDateFormat("EEEE, dd MMM yyyy", Locale("es", "ES")) }
    val dateText = remember(selectedDate) { selectedDate?.let { dateFormatter.format(it) } ?: "Seleccionar Fecha del Evento" }
    val uriHandler = LocalUriHandler.current
    var showAdvancedOptions by remember { mutableStateOf(false) }
    var showSpotifyInfoDialog by remember { mutableStateOf(false) }

    val minimalistColors = TextFieldDefaults.colors(
        focusedContainerColor = WhiteCard,
        unfocusedContainerColor = WhiteCard,
        disabledContainerColor = WhiteCard,
        focusedTextColor = Color.Black,
        unfocusedTextColor = Color.Black,
        focusedIndicatorColor = ElegantBrown,
        unfocusedIndicatorColor = DividerColor,
        cursorColor = ElegantBrown,
        focusedLabelColor = ElegantBrown,
        unfocusedLabelColor = SecondaryTextColor,
        focusedTrailingIconColor = ElegantBrown,
        unfocusedTrailingIconColor = SecondaryTextColor,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .verticalScroll(rememberScrollState())
        ) {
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

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                TextField(
                    value = title,
                    onValueChange = { if (it.length <= 30) onTitleChange(it) },
                    label = { Text("Título de la Clase (Máx 30)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = minimalistColors,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                TextField(
                    value = description,
                    onValueChange = onDescriptionChange,
                    label = { Text("Descripción de la Clase") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = minimalistColors
                )

                // --- DISCIPLINA (OBLIGATORIA) ---
                ExposedDropdownMenuBox(
                    expanded = expandedDiscipline,
                    onExpandedChange = { expandedDiscipline = !expandedDiscipline },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    TextField(
                        readOnly = true,
                        value = discipline,
                        onValueChange = { },
                        label = { Text("Disciplina *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDiscipline) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        colors = minimalistColors
                    )
                    ExposedDropdownMenu(
                        expanded = expandedDiscipline,
                        onDismissRequest = { expandedDiscipline = false },
                        modifier = Modifier.background(WhiteCard)
                    ) {
                        disciplineOptions.forEach { selectionOption ->
                            DropdownMenuItem(
                                text = { Text(selectionOption) },
                                onClick = {
                                    onDisciplineChange(selectionOption)
                                    expandedDiscipline = false
                                }
                            )
                        }
                    }
                }

                // --- SCROLLER HORIZONTAL DE SUBDISCIPLINAS (OPCIONAL) ---
                if (discipline.isNotBlank() && subdisciplineOptions.isNotEmpty()) {
                    Text(
                        text = "Subdisciplina (opcional)",
                        style = MaterialTheme.typography.labelMedium,
                        color = SecondaryTextColor,
                        modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
                    )
                    LazyRow(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(subdisciplineOptions) { sub ->
                            val isSelected = subdiscipline == sub
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    onSubdisciplineChange(if (isSelected) null else sub)
                                },
                                label = { Text(sub) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElegantBrown,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                // --- DIFICULTAD ---
                ExposedDropdownMenuBox(
                    expanded = expandedDifficulty,
                    onExpandedChange = { expandedDifficulty = !expandedDifficulty },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    TextField(
                        readOnly = true,
                        value = difficulty,
                        onValueChange = { },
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
                                onClick = {
                                    onDifficultyChange(selectionOption)
                                    expandedDifficulty = false
                                }
                            )
                        }
                    }
                }

                // --- INSTRUCTOR ---
                TextField(
                    value = instructor,
                    onValueChange = onInstructorChange,
                    label = { Text("Instructor") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = minimalistColors
                )

                // --- FECHA ---
                Button(
                    onClick = onDateClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(bottom = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhiteCard,
                        contentColor = Color.Black
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, DividerColor)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = ElegantBrown
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            dateText,
                            fontWeight = if (selectedDate != null) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = DividerColor, modifier = Modifier.padding(bottom = 8.dp))

                // --- OPCIONES AVANZADAS ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showAdvancedOptions = !showAdvancedOptions }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Opciones Avanzadas",
                            fontWeight = FontWeight.SemiBold,
                            color = AlmostBlack,
                            fontSize = 14.sp
                        )
                        Icon(
                            imageVector = if (showAdvancedOptions) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                            contentDescription = if (showAdvancedOptions) "Ocultar" else "Mostrar",
                            tint = ElegantBrown
                        )
                    }
                }

                if (showAdvancedOptions) {
                    // --- HORARIO OPCIONAL (SOLO INICIO O INICIO Y FIN) ---
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Horario (Opcional)",
                            style = MaterialTheme.typography.labelMedium,
                            color = SecondaryTextColor
                        )
                        if (startTime != null || endTime != null) {
                            TextButton(
                                onClick = onClearTimeClick,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp), tint = ElegantBrown)
                                Spacer(Modifier.width(4.dp))
                                Text("Limpiar", fontSize = 12.sp, color = ElegantBrown)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onStartTimeClick,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, DividerColor),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = WhiteCard,
                                contentColor = Color.Black
                            )
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = ElegantBrown, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = startTime?.let { "Inicio: $it" } ?: "Hora inicio",
                                fontSize = 13.sp,
                                color = if (startTime != null) Color.Black else SecondaryTextColor
                            )
                        }

                        OutlinedButton(
                            onClick = onEndTimeClick,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (isTimeRangeValid) DividerColor else MaterialTheme.colorScheme.error),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = WhiteCard,
                                contentColor = Color.Black
                            )
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = ElegantBrown, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = endTime?.let { "Fin: $it" } ?: "Hora fin",
                                fontSize = 13.sp,
                                color = if (endTime != null) Color.Black else SecondaryTextColor
                            )
                        }
                    }

                    if (!isTimeRangeValid) {
                        Text(
                            text = "La hora de fin no puede ser anterior a la hora de inicio.",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    } else {
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // --- SECCIÓN DE UBICACIÓN ---
                    Text(
                        "Ubicación y Dirección",
                        style = MaterialTheme.typography.labelMedium,
                        color = SecondaryTextColor,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )

                    Button(
                        onClick = { /* TODO: Aquí iría la lógica para abrir el selector de mapa */ },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(bottom = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WhiteCard,
                            contentColor = Color.Black
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, DividerColor)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Place, contentDescription = null, tint = ElegantBrown)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (locationName.isBlank()) "Elegir ubicación en el mapa" else locationName,
                                fontWeight = if (locationName.isBlank()) FontWeight.Normal else FontWeight.SemiBold,
                                color = if (locationName.isBlank()) SecondaryTextColor else Color.Black
                            )
                        }
                    }

                    TextField(
                        value = address,
                        onValueChange = onAddressChange,
                        label = { Text("Dirección Completa") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        colors = minimalistColors,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    // --- SECCIÓN DE PRECIO ---
                    Text(
                        "Configuración de Precio",
                        style = MaterialTheme.typography.labelMedium,
                        color = SecondaryTextColor,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextField(
                            value = price,
                            onValueChange = { onPriceChange(it.filter { char -> char.isDigit() || char == '.' }) },
                            label = { Text("Precio (Opcional)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = minimalistColors,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Next
                            )
                        )

                        TextField(
                            value = currency,
                            onValueChange = onCurrencyChange,
                            label = { Text("Moneda (ej. MXN)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = minimalistColors,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                        )
                    }

                    // --- SPOTIFY ---
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Playlist Spotify (URL)",
                            style = MaterialTheme.typography.labelMedium,
                            color = SpotifyGreen
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = { showSpotifyInfoDialog = true },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Información de Spotify",
                                tint = SpotifyGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                            value = spotifyUrl,
                            onValueChange = onSpotifyUrlChange,
                            label = { Text("Pegar URL aquí") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Uri,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier.weight(1f),
                            colors = minimalistColors
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                uriHandler.openUri("https://open.spotify.com/playlist")
                            },
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(SpotifyGreen)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Abrir Spotify",
                                tint = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- BOTONES DE ACCIÓN ---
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
                        enabled = title.isNotBlank() &&
                                discipline.isNotBlank() &&
                                difficulty.isNotBlank() &&
                                selectedDate != null &&
                                isTimeRangeValid,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElegantBrown,
                            disabledContainerColor = SecondaryTextColor
                        ),
                        elevation = ButtonDefaults.buttonElevation(6.dp)
                    ) { Text("Publicar Clase", color = Color.White) }
                }
            }

            if (showSpotifyInfoDialog) {
                AlertDialog(
                    onDismissRequest = { showSpotifyInfoDialog = false },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = "Información", tint = SpotifyGreen)
                            Spacer(Modifier.width(8.dp))
                            Text("Acerca de la Playlist")
                        }
                    },
                    text = {
                        Text(
                            "Agrega la URL de una playlist de Spotify con música relacionada a la clase " +
                                    "que darás para que tus alumnos conozcan el ambiente musical y el estilo " +
                                    "antes de inscribirse. Esto es opcional, ¡pero recomendado!",
                            fontSize = 14.sp
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { showSpotifyInfoDialog = false }) {
                            Text("Entendido", color = ElegantBrown)
                        }
                    }
                )
            }
        }
    }
}

private fun getTempUri(context: Context, fileName: String): Uri {
    val tempFile = File(context.cacheDir, fileName).apply {
        createNewFile()
        deleteOnExit()
    }
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", tempFile)
}