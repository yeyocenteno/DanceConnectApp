package com.example.danceconnectapp.ui.screens

import android.content.Context
import android.net.Uri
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.yalantis.ucrop.UCrop
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class AspectRatioOption(val label: String, val x: Float, val y: Float) {
    SQUARE("1:1", 1f, 1f),
    STANDARD("3:4", 3f, 4f),
    WIDE("9:16", 9f, 16f),
    FREE("Libre", 0f, 0f) // 0f indica modo libre
}

private fun formatTimeMinutes(hour: Int, minute: Int): String =
    String.format(Locale.US, "%02d:%02d", hour, minute)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddClassScreen(
    onDismiss: () -> Unit,
    onClassCreated: (DanceClass) -> Unit,
    isPublishing: Boolean,
    publishError: String?,
) {
    // 1. Estados de control del flujo
    var currentStep by remember { mutableStateOf(ClassCreationStep.SELECT_IMAGE) }

    BackHandler {
        if (isPublishing) return@BackHandler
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

    var difficulty by remember { mutableStateOf(DEFAULT_CLASS_DIFFICULTY) }
    var instructor by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var spotifyUrl by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var publicationType by remember { mutableStateOf(PublicationType.CLASS) }
    var isFree by remember { mutableStateOf(false) }

    // Horario opcional (en configuración avanzada): solo inicio o inicio y fin
    var startTime by remember { mutableStateOf<String?>(null) }
    var endTime by remember { mutableStateOf<String?>(null) }

    var locationName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var capacity by remember { mutableStateOf("30") }
    var price by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf("MXN") }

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
        DEFAULT_CLASS_DIFFICULTY,
        "No aplica"
    )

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
                        selectedDate = Instant.ofEpochMilli(millis).atOffset(ZoneOffset.UTC).toLocalDate()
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

    val form = ClassPublicationForm(
        title = title,
        discipline = selectedDiscipline,
        difficulty = difficulty,
        date = selectedDate,
        imageUrl = selectedImageUri?.toString() ?: imagePlaceholder,
        type = publicationType,
        isFree = isFree,
        subdiscipline = selectedSubdiscipline,
        instructor = instructor,
        description = description,
        spotifyUrl = spotifyUrl,
        startTime = startTime,
        endTime = endTime,
        location = locationName,
        address = address,
        capacity = capacity,
        price = price,
        currency = currency,
    )
    val publication = form.toDanceClass()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = if (currentStep == ClassCreationStep.SELECT_IMAGE) "1. Seleccionar Foto" else "2. Detalles")
                },
                navigationIcon = {
                    IconButton(
                        enabled = !isPublishing,
                        onClick = {
                            if (currentStep == ClassCreationStep.FILL_DETAILS) currentStep = ClassCreationStep.SELECT_IMAGE else onDismiss()
                        }
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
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
                        publicationType = publicationType,
                        onPublicationTypeChange = {
                            publicationType = it
                            if (it == PublicationType.CLASS) isFree = false
                        },
                        isFree = isFree,
                        onIsFreeChange = {
                            isFree = it
                            if (it) price = ""
                        },
                        isPriceValid = form.isPriceValid,
                        canPublish = publication != null && !isPublishing,
                        isPublishing = isPublishing,
                        publishError = publishError,
                        onSave = { publication?.let(onClassCreated) },
                        onBack = { currentStep = ClassCreationStep.SELECT_IMAGE },
                        startTime = startTime,
                        endTime = endTime,
                        isTimeRangeValid = form.isTimeRangeValid,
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
    val cropColors = MaterialTheme.colorScheme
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
                setToolbarColor(cropColors.primary.toArgb())
                setStatusBarColor(cropColors.surface.toArgb())
                setToolbarWidgetColor(cropColors.onPrimary.toArgb())
                setActiveControlsWidgetColor(cropColors.primary.toArgb())
                setRootViewBackgroundColor(cropColors.background.toArgb())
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
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .padding(vertical = 16.dp)
                .clickable { galleryLauncher.launch("image/*") },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (currentDisplayUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(currentDisplayUri),
                        contentDescription = "Imagen seleccionada",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                        Text("Toca para agregar foto", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { galleryLauncher.launch("image/*") },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Seleccionar de Galería")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (currentDisplayUri != null) {
            TextButton(onClick = { galleryLauncher.launch("image/*") }) {
                Text("Cambiar Imagen", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Toca el área o el botón para seleccionar una foto", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            backgroundColor = MaterialTheme.colorScheme.primary
        )

        Divider(color = MaterialTheme.colorScheme.outlineVariant)

        Text(
            "Imágenes sugeridas:",
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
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
            contentColor = MaterialTheme.colorScheme.onPrimary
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
private fun DetailsFormStep(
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
    selectedDate: LocalDate?,
    onDateClick: () -> Unit,
    publicationType: PublicationType,
    onPublicationTypeChange: (PublicationType) -> Unit,
    isFree: Boolean,
    onIsFreeChange: (Boolean) -> Unit,
    isPriceValid: Boolean,
    canPublish: Boolean,
    isPublishing: Boolean,
    publishError: String?,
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
    val isEvent = publicationType == PublicationType.EVENT
    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", Locale.forLanguageTag("es-MX")) }
    val dateText = selectedDate?.format(dateFormatter)
        ?: if (isEvent) "Seleccionar fecha del evento" else "Seleccionar fecha de la clase"
    val context = LocalContext.current
    var showAdvancedOptions by remember { mutableStateOf(false) }
    var showSpotifyInfoDialog by remember { mutableStateOf(false) }

    val minimalistColors = TextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        disabledContainerColor = MaterialTheme.colorScheme.surface,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
        unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant,
        cursorColor = MaterialTheme.colorScheme.primary,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedTrailingIconColor = MaterialTheme.colorScheme.primary,
        unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .verticalScroll(rememberScrollState())
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !isEvent,
                    onClick = { onPublicationTypeChange(PublicationType.CLASS) },
                    label = { Text("Clase") },
                )
                FilterChip(
                    selected = isEvent,
                    onClick = { onPublicationTypeChange(PublicationType.EVENT) },
                    label = { Text("Evento / Show") },
                )
            }
            if (isEvent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Evento gratuito")
                    Switch(
                        checked = isFree,
                        onCheckedChange = onIsFreeChange,
                        modifier = Modifier.semantics { contentDescription = "Evento gratuito" },
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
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
                    label = { Text(if (isEvent) "Título del evento (máx. 30)" else "Título de la clase (máx. 30)") },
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
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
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
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            dateText,
                            fontWeight = if (selectedDate != null) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(bottom = 8.dp))

                if (!isEvent || !isFree) {
                    // --- SECCIÓN DE PRECIO ---
                    Text(
                        "Configuración de Precio",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextField(
                            value = price,
                            onValueChange = onPriceChange,
                            isError = !isPriceValid,
                            supportingText = if (isPriceValid) null else {
                                { Text("Usa un precio no negativo con hasta 2 decimales.") }
                            },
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
                }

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
                            text = "Opciones avanzadas",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp
                        )
                        Icon(
                            imageVector = if (showAdvancedOptions) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                            contentDescription = if (showAdvancedOptions) "Ocultar" else "Mostrar",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (showAdvancedOptions) {
                    if (!isEvent) {
                        var expandedDifficulty by remember { mutableStateOf(false) }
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
                                modifier = Modifier.background(MaterialTheme.colorScheme.surface)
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
                    }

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
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (startTime != null || endTime != null) {
                            TextButton(
                                onClick = onClearTimeClick,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(4.dp))
                                Text("Limpiar", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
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
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = startTime?.let { "Inicio: $it" } ?: "Hora inicio",
                                fontSize = 13.sp,
                                color = if (startTime != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        OutlinedButton(
                            onClick = onEndTimeClick,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (isTimeRangeValid) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.error),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = endTime?.let { "Fin: $it" } ?: "Hora fin",
                                fontSize = 13.sp,
                                color = if (endTime != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )

                    Button(
                        onClick = { /* TODO: Aquí iría la lógica para abrir el selector de mapa */ },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(bottom = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Place, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (locationName.isBlank()) "Elegir ubicación en el mapa" else locationName,
                                fontWeight = if (locationName.isBlank()) FontWeight.Normal else FontWeight.SemiBold,
                                color = if (locationName.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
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
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = { showSpotifyInfoDialog = true },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Información de Spotify",
                                tint = MaterialTheme.colorScheme.secondary,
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
                                context.openSpotifyLink("https://open.spotify.com/")
                            },
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.secondary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Abrir Spotify",
                                tint = MaterialTheme.colorScheme.onSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (publishError != null) {
                    Text(
                        text = publishError,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }

                // --- BOTONES DE ACCIÓN ---
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        enabled = !isPublishing,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) { Text("Anterior") }

                    Button(
                        onClick = onSave,
                        enabled = canPublish,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        elevation = ButtonDefaults.buttonElevation(6.dp)
                    ) {
                        Text(
                            text = when {
                                isPublishing -> "Publicando…"
                                isEvent -> "Publicar evento"
                                else -> "Publicar clase"
                            },
                        )
                    }
                }
            }

            if (showSpotifyInfoDialog) {
                AlertDialog(
                    onDismissRequest = { showSpotifyInfoDialog = false },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = "Información", tint = MaterialTheme.colorScheme.secondary)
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
                            Text("Entendido", color = MaterialTheme.colorScheme.primary)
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
