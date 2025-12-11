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
import androidx.compose.foundation.border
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import com.example.danceconnectapp.data.DanceStyles
import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.ui.theme.AppBackground
import com.example.danceconnectapp.ui.theme.ElegantBrown
import com.example.danceconnectapp.ui.theme.WhiteCard
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Calendar
import android.util.Log
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import com.example.danceconnectapp.viewmodel.HomeViewModel
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.data.repository.ProfileRepository
import com.example.danceconnectapp.ui.screens.classdetail.ClassDetailViewModel
import com.example.danceconnectapp.ui.screens.classdetail.ClassDetailViewModelFactory
import kotlinx.coroutines.runBlocking


fun getDaysRemaining(dateString: String): Long? {
    return try {
        val classDate = LocalDate.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE)
        val today = LocalDate.now()
        val days = ChronoUnit.DAYS.between(today, classDate)

        // Solo retornamos los días si es en el futuro o hoy (days >= 0)
        if (days >= 0) days else null
    } catch (e: Exception) {
        // Manejo de error de formato (opcional)
        // Log.e("DateUtils", "Error al parsear la fecha: $dateString", e)
        null
    }
}


@OptIn(ExperimentalMaterialApi::class, ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    classes: List<DanceClass>,
    user: UserProfile?,
    isLoading: Boolean,
    //viewModel: NotificationViewModel,
    homeViewModel: HomeViewModel,
    classRepository: ClassRepository,
    onNotificationClick: () -> Unit,
    onAddClassClick: () -> Unit,
    onProfileClick: () -> Unit,
    onPlaylistClick: () -> Unit,
    favoriteClassIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    navController: NavController,
    onPublisherClick: (String) -> Unit,
    onLogoutClick: () -> Unit,
    onSearchUsersClick: () -> Unit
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

        // 🔥 NUEVO ESTADO: Controla si se muestran todos los estilos en el Drawer
        var showAllStyles by remember { mutableStateOf(false) }
        // --- NUEVO ESTADO PARA NOTIFICACIONES ---
        var showNotificationsPanel by remember { mutableStateOf(false) }
        // Cargamos datos mock
        val notifications = remember { getMockNotifications() }
        var showLogoutDialog by remember { mutableStateOf(false) }
        // Estado para controlar qué clase se seleccionó para ver detalles
        var selectedClass by remember { mutableStateOf<DanceClass?>(null) }
        // Estado para controlar la visibilidad del BottomSheet
        var showBottomSheet by remember { mutableStateOf(false) }

        // 1. ESTADO DE SCROLL DE LA GRID
        val gridState = rememberLazyStaggeredGridState()

        // 2. LÓGICA PARA OCULTAR/MOSTRAR BARRA
        var isBottomBarVisible by remember { mutableStateOf(true) }
        var isTopBarVisible by remember { mutableStateOf(true) }


        val context = LocalContext.current
        // Obtenemos la fecha actual para el DatePicker (opcional)
        val calendar = Calendar.getInstance()
        val initialYear = calendar.get(Calendar.YEAR)
        val initialMonth = calendar.get(Calendar.MONTH)
        val initialDay = calendar.get(Calendar.DAY_OF_MONTH)

        // Definimos la conexión de scroll
        val maxTopBarHeightPx = with(LocalDensity.current) { 96.dp.toPx() }
        var scrollOffset by remember { mutableStateOf(0f) }

        val nestedScrollConnection = remember {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    scrollOffset = (scrollOffset + available.y * -1f).coerceIn(0f, maxTopBarHeightPx)
                    return Offset.Zero
                }
            }
        }


        val pullRefreshState = rememberPullRefreshState(
            refreshing = isLoading,
            onRefresh = {
                homeViewModel.loadClasses()   // 🔥 tu función real de recarga
            }
        )

        val prefs = UserPrefs(context)                   // ✅ Creamos UserPrefs
        val classRepository = ClassRepository(prefs)    // ✅ Creamos el repositorio = ProfileRepository(prefs) // ✅ Lo pasamos al repositorio



        // Lógica para abrir el detalle
        fun openClassDetail(danceClass: DanceClass) {
            if (!danceClass.id.isNullOrEmpty()) {   // chequea null y empty
                selectedClass = danceClass
                showBottomSheet = true
            } else {
                Log.e("HOME_SCREEN", "DanceClass sin ID no puede abrir detalle")
            }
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
                        val moreOptions = listOf("Configuración", "Busqueda", "Conócenos", "Cerrar sesión")
                        val optionIcons = mapOf(
                            "Configuración" to Icons.Filled.Settings,
                            "Busqueda" to Icons.Filled.Search,
                            "Conócenos" to Icons.Filled.Info,
                            "Cerrar sesión" to Icons.Filled.ExitToApp,
                        )

                        // Obtenemos el contexto aquí para la Intent
                        val context = LocalContext.current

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
                                    // AQUÍ ESTÁ LA NUEVA LÓGICA DE NAVEGACIÓN
                                    when (option) {
                                        "Busqueda" -> {
                                            onSearchUsersClick() // Llama al callback para navegar a la pantalla de búsqueda
                                        }
                                        "Conócenos" -> {
                                            val instagramUri = Uri.parse("https://www.instagram.com/yeyocenteno")
                                            val intent = Intent(Intent.ACTION_VIEW, instagramUri)
                                            try {
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                Log.e("DRAWER_NAVIGATION", "No se pudo abrir Instagram: $e")
                                            }
                                        }
                                        // 🔥 LÓGICA DE CERRAR SESIÓN
                                        "Cerrar sesión" -> {
                                            showLogoutDialog = true // Muestra el diálogo de confirmación
                                        }
                                        // Aquí pondrías la lógica de navegación para las otras opciones (ej: Configuración)
                                        // "Configuración" -> navController.navigate("settings_route")
                                        // "Cerrar sesión" -> homeViewModel.logout()
                                        else -> {
                                            // Lógica para otras opciones o dejar vacío si no implementado
                                        }
                                    }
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
                Box(modifier = Modifier.fillMaxSize().pullRefresh(pullRefreshState)) {
                    Scaffold(
                        containerColor = AppBackground,
                        modifier = Modifier.nestedScroll(nestedScrollConnection),
                        topBar = {
                            AnimatedVisibility(
                                visible = isTopBarVisible,
                                enter = slideInVertically { -it }, // entra desde arriba
                                exit = slideOutVertically { -it }  // sale hacia arriba
                            ) {
                                TopAppBar(
                                    modifier = Modifier.height(96.dp),
                                    title = {
                                        Image(
                                            painter = painterResource(id = R.drawable.logo_prueba),
                                            contentDescription = "Logo de DanceConnect",
                                            modifier = Modifier.height(85.dp)
                                                .padding(vertical = 4.dp),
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
                            }
                        },
                        // 4. BOTTOM BAR CON ANIMACIÓN (Actualizada)
                        bottomBar = {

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
                                    // 1. Determinar el estado de favorito localmente para esta clase
                                    val isFavorite = favoriteClassIds.contains(danceClass.id)

                                    IconButton(
                                        onClick = {
                                            val classId = danceClass.id
                                            Log.d("FAVORITE_DEBUG", "Click en ID: $classId")

                                            // 💡 CAMBIO AQUI: Usar !classId.isNullOrEmpty()
                                            if (!classId.isNullOrEmpty()) {
                                                onToggleFavorite(classId)
                                                Log.d("FAVORITE_DEBUG", "✅ Llamando a onToggleFavorite con ID: $classId")
                                            } else {
                                                Log.e("FAVORITE_DEBUG", "❌ ID de clase nulo o vacío. Abortando llamada.")
                                            }
                                        },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd) // Posicionarlo en la esquina superior derecha
                                            .padding(8.dp)
                                            .clip(CircleShape) // Opción para un círculo de fondo
                                            .background(Color.White.copy(alpha = 0.8f)) // Fondo blanco semitransparente
                                            .size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                            contentDescription = "Favorito",
                                            tint = if (isFavorite) Color(0xFFC70039) else Color.Gray, // Rojo más profundo
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }


                    PullRefreshIndicator(
                        refreshing = isLoading,
                        state = pullRefreshState,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )

                    // --- MODAL BOTTOM SHEET DE DETALLE DE CLASE ---
                    if (showBottomSheet && selectedClass != null) {
                        selectedClass?.let { danceClass ->
                            // Aseguramos que danceClass.id no sea nulo
                            val classId = danceClass.id
                            if (!classId.isNullOrEmpty()) {
                                val classDetailViewModel: ClassDetailViewModel = viewModel(
                                    factory = ClassDetailViewModelFactory(
                                        classRepository = classRepository,
                                        classId = classId,
                                        profileRepository = ProfileRepository(prefs),// ya es String no-null
                                    )
                                )

                                ModalBottomSheet(
                                    onDismissRequest = { showBottomSheet = false },
                                    containerColor = Color.White
                                ) {
                                    ClassDetailContent(
                                        classId = danceClass.id,
                                        danceClass = danceClass,
                                        navController = navController,
                                        viewModel = classDetailViewModel,
                                        onClose = { showBottomSheet = false },
                                        isFavorite = favoriteClassIds.contains(danceClass.id),
                                        onToggleFavorite = {
                                            onToggleFavorite(danceClass.id)
                                        },
                                        publisherId = danceClass.publisherId,
                                        publisherUsername = danceClass.publisherUsername,
                                        publisherImageUrl = danceClass.publisherImageUrl,
                                        onPublisherClick = onPublisherClick,
                                        onDeleteClass = { classId ->
                                            // 1. Ejecuta la función de borrado del ViewModel
                                            homeViewModel.deleteClass(classId)
                                            // 2. Cierra la ventana modal
                                            showBottomSheet = false
                                            // 3. Opcional: Mostrar un Toast de éxito (lo manejaría el VM o se podría agregar aquí)
                                        }
                                    )
                                }
                            } else {
                                Log.e("HOME_SCREEN", "DanceClass sin ID no puede abrir detalle")
                            }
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
                                // Formateamos la fecha seleccionada para que sea YYYY-MM-DD
                                val formattedDate = "%d-%02d-%02d".format(year, month + 1, dayOfMonth)
                                // Establecemos la fecha formateada en el estado
                                selectedDateFilter = formattedDate
                                showDatePicker = false // Ocultamos el diálogo

                                // NOTA: Aquí podrías querer llamar a viewModel.loadClasses() para asegurar
                                // que el filtro se aplique si no usa un estado observable directo.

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
        if (showLogoutDialog) {
            MinimalLogoutConfirmationDialog(
                onDismiss = { showLogoutDialog = false },
                onConfirm = {
                    showLogoutDialog = false
                    // Lógica real de cerrar sesión
                    //homeViewModel.logout() // 🚨 ASUME que tienes un método logout() en HomeViewModel
                    Log.d("LOGOUT", "Usuario ha confirmado cerrar sesión.")
                }
            )
        }
    } // Cierre del else de isLoading
}


// 🔥 NUEVO COMPOSABLE PARA EL DIÁLOGO MINIMALISTA
@Composable
fun MinimalLogoutConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(12.dp),
        title = {
            Text(
                "¿Cerrar Sesión?",
                fontWeight = FontWeight.Bold,
                color = ElegantBrown,
                fontSize = 20.sp
            )
        },
        text = {
            Text(
                "Estás a punto de cerrar tu sesión. ¿Quieres confirmar?",
                color = Color.DarkGray
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
            ) {
                Text("Cerrar Sesión", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = ElegantBrown)
            ) {
                Text("Cancelar")
            }
        }
    )
}
@Composable
fun FullScreenImageDialog(
    imageUrl: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false  // Permite que ocupe toda la pantalla
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { onDismiss() }, // Cierra al tocar cualquier parte
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = rememberAsyncImagePainter(imageUrl),
                contentDescription = "Imagen de la clase a pantalla completa",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
            )

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.3f)) // pequeño fondo solo para el botón
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = Color.Black)
            }
        }
    }
}

@Composable
fun CollapsingTopBar(
    maxHeight: Dp = 96.dp,
    minHeight: Dp = 56.dp,
    scrollOffset: Float,
    titleContent: @Composable () -> Unit,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {}
) {
    val heightPx = with(LocalDensity.current) { maxHeight.toPx() - scrollOffset }
    val coercedHeight = heightPx.coerceIn(with(LocalDensity.current) { minHeight.toPx() }, with(LocalDensity.current) { maxHeight.toPx() })
    val animatedHeight by animateDpAsState(targetValue = with(LocalDensity.current) { coercedHeight.toDp() })

    TopAppBar(
        modifier = Modifier.height(animatedHeight),
        title = titleContent,
        navigationIcon = navigationIcon,
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
    )
}


// DUMMY Componente ActionButton y NotificationPanel para compilar
//@Composable fun ActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, onClick: () -> Unit) {}
@Composable fun NotificationPanel(isVisible: Boolean, onClose: () -> Unit, notifications: List<Any>) {}