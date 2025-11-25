package com.example.danceconnectapp.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch
import com.example.danceconnectapp.R
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.example.danceconnectapp.data.DanceStyles
// import java.sql.Date // Descomentado: Innecesario si solo usas util.Calendar
import java.util.Calendar

// --- PALETA DE COLORES PERSONALIZADA ---
val AppBackground = Color(0xFFF0F0F0)
val BottomBarColor = Color(0xFFE0E0E0)
val ElegantBrown = Color(0xFF6D4C41)
val WhiteCard = Color(0xFFFFFFFF)

// 1. Modelo de datos
data class DanceClass(
    val id: String,
    val title: String,
    val style: String,
    val difficulty: String,
    val date: String,
    val imageUrl: String,
    val instructorName: String = "Instructor Desconocido",
    val description: String = "Aprende los mejores pasos en esta clase intensiva diseñada para mejorar tu técnica y ritmo.",
    val spotifyPlaylistUrl: String? = null
)

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    classes: List<DanceClass>,
    isLoading: Boolean,
    onNotificationClick: () -> Unit,
    onAddClassClick: () -> Unit,
    onProfileClick: () -> Unit,
    onPlaylistClick: () -> Unit,
    // onSaveNewClass: (DanceClass) -> Unit
) {
    if (isLoading) {
        // Muestra un indicador de carga centrado
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = ElegantBrown)
        }
    } else {

        var drawerState = rememberDrawerState(DrawerValue.Closed)

        var selectedFilterStyle by remember { mutableStateOf("Todos") }
        var selectedFilterDifficulty by remember { mutableStateOf("Todos") }
        var selectedDateFilter by remember { mutableStateOf<String?>(null) } // Filtro por fecha

        val scope = rememberCoroutineScope()
        var showDatePicker by remember { mutableStateOf(false) } // Visibilidad del DatePicker
        var favoriteClassIds by remember { mutableStateOf(setOf<String>()) } // IDs de clases favoritas

        // 🔥 NUEVO ESTADO: Controla si se muestran todos los estilos en el Drawer
        var showAllStyles by remember { mutableStateOf(false) }
        // --- NUEVO ESTADO PARA NOTIFICACIONES ---
        var showNotificationsPanel by remember { mutableStateOf(false) }
        // Cargamos datos mock
        val notifications = remember { getMockNotifications() }

        // Estado para controlar qué clase se seleccionó para ver detalles
        var selectedClass by remember { mutableStateOf<DanceClass?>(null) }
        // Estado para controlar la visibilidad del BottomSheet
        var showBottomSheet by remember { mutableStateOf(false) }

        // 1. ESTADO DE SCROLL DE LA GRID
        val gridState = rememberLazyStaggeredGridState()

        // 2. LÓGICA PARA OCULTAR/MOSTRAR BARRA
        var isBottomBarVisible by remember { mutableStateOf(true) }

        val context = LocalContext.current
        // Obtenemos la fecha actual para el DatePicker (opcional)
        val calendar = Calendar.getInstance()
        val initialYear = calendar.get(Calendar.YEAR)
        val initialMonth = calendar.get(Calendar.MONTH)
        val initialDay = calendar.get(Calendar.DAY_OF_MONTH)

        // Definimos la conexión de scroll
        val nestedScrollConnection = remember {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    // Si el usuario desliza hacia abajo (available.y < 0), ocultamos la barra
                    if (available.y < -5f) {
                        isBottomBarVisible = false
                    }
                    // Si el usuario desliza hacia arriba (available.y > 0), mostramos la barra
                    else if (available.y > 5f) {
                        isBottomBarVisible = true
                    }
                    return Offset.Zero
                }
            }
        }

        // ⭐️ LÓGICA PARA AÑADIR/QUITAR FAVORITOS
        fun toggleFavorite(classId: String) {
            favoriteClassIds = if (favoriteClassIds.contains(classId)) {
                favoriteClassIds - classId // Quitar de favoritos
            } else {
                favoriteClassIds + classId // Añadir a favoritos
            }
        }

        // Lógica para abrir el detalle
        fun openClassDetail(danceClass: DanceClass) {
            selectedClass = danceClass
            showBottomSheet = true
        }

        // Lista de estilos completa (incluyendo "Todos")
        val allStyleFilters = listOf("Todos") + DanceStyles.all

        // Estilos visibles iniciales (primeros 6)
        val initialStyleFilters = allStyleFilters.take(6)

        // Lista de dificultades (sin cambios)
        val difficultyFilters = listOf("Todos", "Principiante", "Intermedio", "Avanzado", "MasterClass")

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.fillMaxHeight().width(300.dp),
                    drawerContainerColor = WhiteCard
                ) {
                    BackHandler(enabled = drawerState.isOpen) {
                        scope.launch { drawerState.close() }
                    }

                    Column(modifier = Modifier
                        .padding(vertical = 16.dp)
                        .verticalScroll(rememberScrollState())
                    ) {

                        // --- 1. ENCABEZADO Y PERFIL (SIN CAMBIOS) ---
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_prueba),
                                contentDescription = "Logo de DanceConnect",
                                modifier = Modifier.height(80.dp).padding(bottom = 4.dp),
                                contentScale = ContentScale.Fit
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                        }

                        // Opción de PERFIL
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Filled.AccountCircle, contentDescription = "Perfil", tint = ElegantBrown) },
                            label = { Text("Mi Perfil", fontWeight = FontWeight.SemiBold) },
                            selected = false,
                            onClick = {
                                scope.launch { drawerState.close() }
                                onProfileClick()
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = ElegantBrown.copy(alpha = 0.1f),
                                unselectedTextColor = Color.DarkGray
                            )
                        )

                        Divider(modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp))

                        // --- 2. SECCIÓN DE FILTROS ---
                        Text(
                            "FILTRAR CLASES",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = ElegantBrown,
                            modifier = Modifier.padding(start = 16.dp, bottom = 4.dp)
                        )

                        // a) FILTRO POR ESTILO
                        Text("Estilo:", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp))

                        val displayedStyleFilters = if (showAllStyles) allStyleFilters else initialStyleFilters

                        FlowRow(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            displayedStyleFilters.forEach { style ->
                                FilterChip(
                                    selected = selectedFilterStyle == style,
                                    onClick = { selectedFilterStyle = style },
                                    label = { Text(style) },
                                    leadingIcon = if (selectedFilterStyle == style) {
                                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                    } else null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = Color(0xFFF0F0F0),
                                        labelColor = Color.DarkGray,
                                        selectedContainerColor = ElegantBrown,
                                        selectedLabelColor = Color.White,
                                        selectedLeadingIconColor = Color.White
                                    )
                                )
                            }
                        }

                        // 🔥 BOTÓN "VER MÁS/VER MENOS"
                        if (allStyleFilters.size > 6) {
                            TextButton(
                                onClick = { showAllStyles = !showAllStyles },
                                modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 8.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = if (showAllStyles) "Ver Menos ▲" else "Ver Más (${allStyleFilters.size - 6} estilos más) ▼",
                                    fontWeight = FontWeight.SemiBold,
                                    color = ElegantBrown,
                                    fontSize = 14.sp
                                )
                            }
                        }


                        Divider(modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp))

                        // b) FILTRO POR DIFICULTAD (CHIPS)
                        Text("Dificultad:", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 4.dp))
                        FlowRow(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            difficultyFilters.forEach { difficulty ->
                                FilterChip(
                                    selected = selectedFilterDifficulty == difficulty,
                                    onClick = { selectedFilterDifficulty = difficulty },
                                    label = { Text(difficulty) },
                                    leadingIcon = if (selectedFilterDifficulty == difficulty) {
                                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                    } else null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = Color(0xFFF0F0F0),
                                        labelColor = Color.DarkGray,
                                        selectedContainerColor = ElegantBrown,
                                        selectedLabelColor = Color.White,
                                        selectedLeadingIconColor = Color.White
                                    )
                                )
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp))

                        // c) FILTRO POR FECHA (Botón)
                        Text("Fecha:", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 8.dp))
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // 1. Botón de Seleccionar Fecha
                            OutlinedButton(
                                onClick = { showDatePicker = true }, // Muestra el selector
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ElegantBrown),
                                border = BorderStroke(1.dp, ElegantBrown)
                            ) {
                                Icon(Icons.Filled.CalendarMonth, contentDescription = "Fecha", modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(selectedDateFilter ?: "Seleccionar Fecha")
                            }

                            // 2. Botón para Limpiar el Filtro de Fecha
                            if (selectedDateFilter != null) {
                                IconButton(
                                    onClick = { selectedDateFilter = null }, // Limpia el filtro
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(ElegantBrown)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Limpiar Fecha", tint = Color.White)
                                }
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp))

                        // --- 3. OPCIONES ADICIONALES ---
                        val moreOptions = listOf("Configuración", "Seguridad", "Ayuda", "Conócenos", "Cerrar sesión")
                        val optionIcons = mapOf(
                            "Configuración" to Icons.Filled.Settings,
                            "Seguridad" to Icons.Filled.Lock,
                            "Ayuda" to Icons.Filled.Help,
                            "Conócenos" to Icons.Filled.Info,
                            "Cerrar sesión" to Icons.Filled.ExitToApp,
                        )

                        moreOptions.forEach { option ->
                            NavigationDrawerItem(
                                icon = {
                                    Icon(
                                        optionIcons[option] ?: Icons.Filled.ArrowRight,
                                        contentDescription = option,
                                        tint = if (option == "Cerrar sesión") Color.Red else Color.DarkGray
                                    )
                                },
                                label = {
                                    Text(
                                        option,
                                        fontWeight = FontWeight.Normal,
                                        color = if (option == "Cerrar sesión") Color.Red else Color.DarkGray
                                    )
                                },
                                selected = false,
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    // Aquí pondrías la lógica de navegación para cada opción
                                },
                                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                                colors = NavigationDrawerItemDefaults.colors(
                                    unselectedContainerColor = Color.Transparent,
                                    unselectedTextColor = Color.DarkGray
                                )
                            )
                        }
                    }
                }
            },
            content = {
                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        containerColor = AppBackground,
                        modifier = Modifier.nestedScroll(nestedScrollConnection),
                        topBar = {
                            TopAppBar(
                                modifier = Modifier.height(96.dp),
                                title = {
                                    Image(
                                        painter = painterResource(id = R.drawable.logo_prueba),
                                        contentDescription = "Logo de DanceConnect",
                                        modifier = Modifier.height(85.dp).padding(vertical = 4.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                },
                                navigationIcon = {
                                    IconButton(onClick = { scope.launch { if (drawerState.isClosed) drawerState.open() else drawerState.close() } }) {
                                        Icon(Icons.Filled.Menu, contentDescription = "Menú")
                                    }
                                },
                                actions = {
                                    // ACÁ CONECTAMOS EL BOTÓN
                                    IconButton(onClick = { showNotificationsPanel = true }) {
                                        // Indicador visual de "no leído" (punto rojo) opcional
                                        Box {
                                            Icon(
                                                Icons.Rounded.NotificationsNone,
                                                contentDescription = "Notificaciones"
                                            )
                                            // Punto rojo si hay notificaciones sin leer (Lógica visual extra)
                                            if (notifications.any { !it.isRead }) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .background(Color.Red, CircleShape)
                                                        .align(Alignment.TopEnd)
                                                )
                                            }
                                        }
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                            )
                        },
                        // 4. BOTTOM BAR CON ANIMACIÓN (Actualizada)
                        bottomBar = {
                            AnimatedVisibility(
                                visible = isBottomBarVisible,
                                modifier = Modifier,
                                enter = slideInVertically { it },
                                exit = slideOutVertically { it }
                            ) {
                                BottomAppBar(
                                    modifier = Modifier
                                        .height(75.dp)
                                        .shadow(elevation = 10.dp),
                                    contentPadding = PaddingValues(0.dp),
                                    containerColor = Color.White,
                                    content = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceAround,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // 1. Playlists
                                            IconButton(onClick = onPlaylistClick) {
                                                Icon(
                                                    imageVector = Icons.Outlined.LibraryMusic,
                                                    contentDescription = "Playlists",
                                                    tint = Color.Gray,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }

                                            // 2. AGREGAR
                                            IconButton(onClick = onAddClassClick) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Add,
                                                    contentDescription = "Subir clase",
                                                    tint = Color.Gray,
                                                    modifier = Modifier.size(32.dp)
                                                )
                                            }

                                            // 3. Perfil
                                            IconButton(onClick = onProfileClick) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Person,
                                                    contentDescription = "Perfil",
                                                    tint = Color.Gray,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    ) { padding ->
                        val filteredClasses = classes.filter { danceClass ->
                            val styleMatch =
                                selectedFilterStyle == "Todos" || danceClass.style == selectedFilterStyle
                            val difficultyMatch =
                                selectedFilterDifficulty == "Todos" || danceClass.difficulty == selectedFilterDifficulty
                            // 🔥 Lógica de filtrado por fecha
                            val dateMatch = if (selectedDateFilter == null) {
                                true
                            } else {
                                danceClass.date == selectedDateFilter
                            }
                            // 🔥 Aplicar todos los filtros
                            styleMatch && difficultyMatch && dateMatch
                        }

                        LazyVerticalStaggeredGrid(
                            state = gridState,
                            columns = StaggeredGridCells.Fixed(2),
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFFF5F5F5))
                                .padding(padding),
                            contentPadding = PaddingValues(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalItemSpacing = 12.dp
                        ) {
                            items(items = filteredClasses) { danceClass ->
                                // ⭐️ CORRECCIÓN: Usar Box para superponer el corazón
                                Box(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // ... (Tu código de Card) ...
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { openClassDetail(danceClass) },
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Image(
                                                painter = rememberAsyncImagePainter(danceClass.imageUrl),
                                                contentDescription = danceClass.title,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .defaultMinSize(minHeight = 160.dp),
                                                contentScale = ContentScale.Crop
                                            )
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text(
                                                    danceClass.title,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp,
                                                    lineHeight = 20.sp
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    "${danceClass.style} • ${danceClass.difficulty}",
                                                    color = Color.Gray,
                                                    fontSize = 13.sp
                                                )
                                            }
                                        }
                                    }

                                    // ⭐️ BOTÓN DE FAVORITO SUPERPUESTO (Corregido)
                                    val isFavorite = favoriteClassIds.contains(danceClass.id)
                                    IconButton(
                                        onClick = { toggleFavorite(danceClass.id) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.4f))
                                    ) {
                                        Icon(
                                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                            contentDescription = "Añadir a Favoritos",
                                            tint = if (isFavorite) Color.Red else Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // --- MODAL BOTTOM SHEET DE DETALLE DE CLASE ---
                    if (showBottomSheet && selectedClass != null) {
                        ModalBottomSheet(
                            onDismissRequest = { showBottomSheet = false },
                            containerColor = Color.White
                        ) {
                            // ⭐️ Pasar estados y callbacks de Favoritos
                            ClassDetailContent(
                                danceClass = selectedClass!!,
                                onClose = { showBottomSheet = false },
                                isFavorite = favoriteClassIds.contains(selectedClass!!.id),
                                onToggleFavorite = { toggleFavorite(selectedClass!!.id) }
                            )
                        }
                    }

                    // --- PANEL DE NOTIFICACIONES ---
                    NotificationPanel(
                        isVisible = showNotificationsPanel,
                        onClose = { showNotificationsPanel = false },
                        notifications = notifications
                    )

                    // --- DIÁLOGO DE SELECCIÓN DE FECHA (CORREGIDO: DEBE ESTAR FUERA DEL COMPOSABLE DEL ACTION ICON) ---
                    if (showDatePicker) {
                        val datePickerDialog = android.app.DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth ->
                                // Formateamos la fecha seleccionada (Día/Mes/Año)
                                val formattedDate = "%02d/%02d/%d".format(dayOfMonth, month + 1, year)
                                selectedDateFilter = formattedDate
                                showDatePicker = false
                            },
                            initialYear,
                            initialMonth,
                            initialDay
                        )
                        datePickerDialog.setOnDismissListener {
                            showDatePicker = false
                        }
                        // Usar rememberUpdatedState si fuera necesario, pero showDatePicker = true ya se encarga
                        // de que se muestre una sola vez cuando el estado cambia.
                        // El `DatePickerDialog` de Android es una vista, no un Composable, por eso se maneja así.
                        datePickerDialog.show()
                    }
                }
            }
        )
    } // Cierre del else de isLoading
}

// 4. COMPONENTE DE DETALLE DE LA CLASE (Dentro del BottomSheet)
@Composable
fun ClassDetailContent(
    danceClass: DanceClass,
    onClose: () -> Unit,
    // ⭐️ Nuevos parámetros para Favoritos
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        // Imagen Principal
        Box(modifier = Modifier.height(250.dp).fillMaxWidth()) {
            Image(
                painter = rememberAsyncImagePainter(danceClass.imageUrl),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Degradado
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)),
                        startY = 300f
                    ))
            )

            // Botón de cerrar
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = Color.White)
            }

            // ⭐️ Botón de Favorito en el Detalle
            IconButton(
                onClick = onToggleFavorite, // Llama a la acción para cambiar el estado
                modifier = Modifier
                    .align(Alignment.TopStart) // Colocado en la esquina opuesta
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Toggle Favorite",
                    tint = if (isFavorite) Color.Red else Color.White
                )
            }


            Text(
                text = danceClass.title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            )
        }

        Column(modifier = Modifier.padding(16.dp)) {
            // Info Instructor
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Instructor: ${danceClass.instructorName}",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "${danceClass.style} - Nivel ${danceClass.difficulty}", color = Color.Gray)

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Sobre la clase", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = danceClass.description, lineHeight = 22.sp, color = Color.DarkGray)

            Spacer(modifier = Modifier.height(24.dp))

            // ⭐️ BOTONES DE ACCIÓN RESTAURADOS
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                // 1. Reservar
                ActionButton(
                    icon = Icons.Filled.EventAvailable,
                    text = "Reservar",
                    onClick = { /* Lógica de reserva */ }
                )

                // 2. Contactar (Email)
                ActionButton(
                    icon = Icons.Filled.Email,
                    text = "Contactar",
                    onClick = { /* Lógica de contacto */ }
                )

                // 3. Mensaje (Chat)
                ActionButton(
                    icon = Icons.Filled.Chat,
                    text = "Mensaje",
                    onClick = { /* Lógica de chat */ }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Divider()
            Spacer(modifier = Modifier.height(16.dp))

            // ⭐️ SECCIÓN DE PLAYLIST DE SPOTIFY RESTAURADA
            if (danceClass.spotifyPlaylistUrl != null) {
                Text(text = "Música de la clase", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        // Abrir URL de Spotify
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(danceClass.spotifyPlaylistUrl))
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)) // Verde Spotify
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.spotify_logo_placeholder), // **NECESITAS ESTE RECURSO**
                        contentDescription = "Abrir Playlist en Spotify",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Abrir en Spotify", color = Color.White)
                }
            }
        }
    }
}

// ⚠️ NECESITAS DEFINIR EL COMPONENTE ActionButton si no existe
@Composable
fun ActionButton(icon: ImageVector, text: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Icon(icon, contentDescription = text, tint = ElegantBrown, modifier = Modifier.size(36.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text, fontSize = 12.sp, color = ElegantBrown, fontWeight = FontWeight.Medium)
    }
}

// DUMMY Componente ActionButton y NotificationPanel para compilar
//@Composable fun ActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, onClick: () -> Unit) {}
@Composable fun NotificationPanel(isVisible: Boolean, onClose: () -> Unit, notifications: List<Any>) {}