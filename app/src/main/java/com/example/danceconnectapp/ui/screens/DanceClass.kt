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
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import java.sql.Date
// Si usas java.util.Calendar para crear fechas futuras:
import java.util.Calendar

// --- PALETA DE COLORES PERSONALIZADA ---
val AppBackground = Color(0xFFF0F0F0)    // Mismo del Splash/Login
val BottomBarColor = Color(0xFFE0E0E0)   // Ligeramente más oscuro que el fondo
val ElegantBrown = Color(0xFF6D4C41)     // Café "Moca" elegante
val WhiteCard = Color(0xFFFFFFFF)

// 1. Actualizamos el modelo de datos para incluir info extra (Playlist, Instructor, etc.)
data class DanceClass(
    // 🔥 CAMBIO CRÍTICO: El ID como clave única
    val id: String,
    val title: String,
    val style: String,
    val difficulty: String,
    val date: Date,
    val imageUrl: String,
    val instructorName: String = "Instructor Desconocido",
    val description: String = "Aprende los mejores pasos en esta clase intensiva diseñada para mejorar tu técnica y ritmo.",
    val spotifyPlaylistUrl: String? = null // Opcional: URL de la playlist
)

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    classes: List<DanceClass>,
    onNotificationClick: () -> Unit,
    onAddClassClick: () -> Unit,
    onProfileClick: () -> Unit,
    onPlaylistClick: () -> Unit,
    onSaveNewClass: (DanceClass) -> Unit
) {
    var drawerState = rememberDrawerState(DrawerValue.Closed)

    var selectedFilterStyle by remember { mutableStateOf("Todos") }
    var selectedFilterDifficulty by remember { mutableStateOf("Todos") } // Nuevo estado para dificultad
    val scope = rememberCoroutineScope()

    // --- NUEVO ESTADO PARA NOTIFICACIONES ---
    var showNotificationsPanel by remember { mutableStateOf(false) }
    // Cargamos datos mock
    val notifications = remember { getMockNotifications() }

    // NUEVO ESTADO: Controla la visibilidad del modal de creación de clase
    var showClassCreationModal by remember { mutableStateOf(false) }
    // Estado para controlar qué clase se seleccionó para ver detalles
    var selectedClass by remember { mutableStateOf<DanceClass?>(null) }
    // Estado para controlar la visibilidad del BottomSheet
    var showBottomSheet by remember { mutableStateOf(false) }

    // 1. ESTADO DE SCROLL DE LA GRID
    val gridState = rememberLazyStaggeredGridState()

    // 2. LÓGICA PARA OCULTAR/MOSTRAR BARRA
    var isBottomBarVisible by remember { mutableStateOf(true) }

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
    // Lógica para abrir el detalle
    fun openClassDetail(danceClass: DanceClass) {
        selectedClass = danceClass
        showBottomSheet = true
    }

    // Lista de estilos
    val styleFilters = listOf("Todos", "Hip-Hop", "Salsa", "Ballet", "Jazz")
    // Lista de dificultades
    val difficultyFilters = listOf("Todos", "Principiante", "Intermedio", "Avanzado", "MasterClass")

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                // Se mantiene el ancho, pero el contenido será más eficiente
                modifier = Modifier.fillMaxHeight().width(300.dp),
                drawerContainerColor = WhiteCard
            ) {
                BackHandler(enabled = drawerState.isOpen) {
                    scope.launch { drawerState.close() }
                }

                // CONTENIDO DEL DRAWER COMPACTO Y COMPLETO
                Column(modifier = Modifier.padding(vertical = 16.dp)) {

                    // --- 1. ENCABEZADO Y PERFIL ---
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

                    // --- 2. SECCIÓN DE FILTROS (COMPACTADA CON CHIPS) ---
                    Text(
                        "FILTRAR CLASES",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = ElegantBrown,
                        modifier = Modifier.padding(start = 16.dp, bottom = 4.dp)
                    )

                    // a) FILTRO POR ESTILO (CHIPS)
                    Text("Estilo:", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp))
                    FlowRow(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        styleFilters.forEach { style ->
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
                    OutlinedButton(
                        onClick = { /* Lógica para abrir el selector de fechas */ },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElegantBrown),
                        border = BorderStroke(1.dp, ElegantBrown)
                    ) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = "Fecha", modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Seleccionar Fecha")
                    }


                    Divider(modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp))

                    // --- 3. OPCIONES ADICIONALES (COMPLETAS) ---
                    val moreOptions = listOf("Configuración", "Seguridad", "Ayuda", "Conócenos", "Cerrar sesión")
                    val optionIcons = mapOf(
                        "Configuración" to Icons.Filled.Settings,
                        "Seguridad" to Icons.Filled.Lock,
                        "Ayuda" to Icons.Filled.Help,
                        "Conócenos" to Icons.Filled.Info,
                        "Cerrar sesión" to Icons.Filled.ExitToApp,
                    )

                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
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
            }
        },
        content = {
            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    containerColor = AppBackground, // 1. Color de fondo general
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
                            visible = isBottomBarVisible,   // ← CORREGIDO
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
                                                modifier = Modifier.size(28.dp) // Un pelín más grandes para mejor toque
                                            )
                                        }

                                        // 2. AGREGAR (Ahora igual que los demás)
                                        IconButton(onClick = { showClassCreationModal = true }) {
                                            Icon(
                                                imageVector = Icons.Outlined.Add, // Icono + simple
                                                contentDescription = "Subir clase",
                                                tint = Color.Gray, // Mismo color gris
                                                modifier = Modifier.size(32.dp) // Ligeramente más grande que los laterales para destacar sutilmente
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
                        styleMatch && difficultyMatch
                    }

                    LazyVerticalStaggeredGrid(
                        state = gridState, // 5. IMPORTANTE: ASIGNAR EL ESTADO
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
                            // ... (Tu código de Card igual que antes) ...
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
                        }
                    }
                }

                // ... (Tus modales de BottomSheet y Creación de Clase igual que antes) ...
                if (showBottomSheet && selectedClass != null) {
                    ModalBottomSheet(
                        onDismissRequest = { showBottomSheet = false },
                        containerColor = Color.White
                    ) {
                        ClassDetailContent(danceClass = selectedClass!!)
                    }
                }

                if (showClassCreationModal) {
                    AddClassScreen(
                        onDismiss = { showClassCreationModal = false },
                        onClassCreated = { newClass ->
                            onSaveNewClass(newClass)
                            showClassCreationModal = false
                        }
                    )
                }
                NotificationPanel(
                    isVisible = showNotificationsPanel,
                    onClose = { showNotificationsPanel = false },
                    notifications = notifications
                )
            }
        }
    )
}

// 4. COMPONENTE DE DETALLE DE LA CLASE (Dentro del BottomSheet)
@Composable
fun ClassDetailContent(danceClass: DanceClass) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp) // Espacio para la barra de navegación del sistema
    ) {
        // Imagen Principal
        Box(modifier = Modifier.height(250.dp).fillMaxWidth()) {
            Image(
                painter = rememberAsyncImagePainter(danceClass.imageUrl),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Botón de cerrar visual (opcional, ya que el sheet se desliza)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)),
                        startY = 300f
                    ))
            )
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

            // Botones de Acción
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                ActionButton(icon = Icons.Filled.EventAvailable, text = "Reservar") { /* Lógica de reserva */ }
                ActionButton(icon = Icons.Filled.Email, text = "Contactar") { /* Lógica de contacto */ }
                ActionButton(icon = Icons.Filled.Chat, text = "Mensaje") { /* Lógica de chat */ }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Divider()
            Spacer(modifier = Modifier.height(16.dp))

            // Sección de Playlist (Backend Spotify)
            if (danceClass.spotifyPlaylistUrl != null) {
                Text(text = "Música de la clase", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1DB954)), // Color Spotify
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            // Intent para abrir Spotify
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(danceClass.spotifyPlaylistUrl))
                            context.startActivity(intent)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.LibraryMusic, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Reproducir Playlist", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Abrir en Spotify", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        }
                    }
                }
            } else {
                // Placeholder si no hay playlist asignada
                Text(text = "El instructor no ha añadido música aún.", color = Color.Gray, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
            }
        }
    }
}

@Composable
fun ActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = text, tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    // Helper simple para crear una fecha futura para los ejemplos
    fun getFutureSqlDate(days: Int): Date {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, days)
        // java.util.Date a java.sql.Date (ambos usan el timestamp long)
        return Date(calendar.timeInMillis)
    }

    val sampleClasses = listOf(
        DanceClass("fbedf","Hip-Hop Power", "Hip-Hop", "Intermedio",date = getFutureSqlDate(7), "https://picsum.photos/300/300", spotifyPlaylistUrl = "https://open.spotify.com/playlist/37i9dQZF1DX0XUsuxWHRQd"),
        DanceClass("fbfbf","Salsa Rápida", "Salsa", "Principiante",date = getFutureSqlDate(3), "https://picsum.photos/300/400"),
        DanceClass("fbfbh","Tap Avanzado", "Tap", "Avanzado",date = getFutureSqlDate(7), "https://picsum.photos/400/300"),
        )

    HomeScreen(
        classes = sampleClasses,
        onNotificationClick = {},
        onAddClassClick = {},
        onProfileClick = {},
        onPlaylistClick = {},
        onSaveNewClass = {}
    )
}