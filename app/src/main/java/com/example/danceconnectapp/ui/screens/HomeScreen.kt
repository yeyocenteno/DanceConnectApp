package com.example.danceconnectapp.ui.screens

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TheaterComedy
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.danceconnectapp.data.ArtDisciplines
import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.ui.theme.disciplineAccent
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.data.repository.ProfileRepository
import com.example.danceconnectapp.viewmodel.HomeViewModel
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
private fun FeedFilterMenu(
    label: String,
    selected: String,
    options: List<String>,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                Text(selected, modifier = Modifier.weight(1f))
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                option,
                                fontWeight = if (option == selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            expanded = false
                            onSelected(option)
                        }
                    )
                }
            }
        }
    }
}

private fun resolveEffectiveDiscipline(danceClass: DanceClass): String {
    return danceClass.discipline?.takeIf { it.isNotBlank() }
        ?: if (!danceClass.style.isNullOrBlank()) "Danza" else ""
}

private fun disciplineMinimalIcon(discipline: String): ImageVector {
    return when (discipline.trim().lowercase()) {
        "danza" -> Icons.Outlined.DirectionsWalk
        "música", "musica" -> Icons.Outlined.MusicNote
        "teatro" -> Icons.Outlined.TheaterComedy
        "artes visuales", "artes plásticas", "artes plasticas", "pintura", "dibujo" -> Icons.Outlined.Palette
        "artes circenses", "circo" -> Icons.Outlined.AutoAwesome
        "literatura", "escritura" -> Icons.Outlined.MenuBook
        "cine", "audiovisual", "fotografía", "fotografia" -> Icons.Outlined.MovieCreation
        else -> Icons.Outlined.Palette
    }
}

@OptIn(
    ExperimentalMaterialApi::class,
    ExperimentalFoundationApi::class,
    ExperimentalMaterial3Api::class
)
@Composable
fun HomeScreen(
    classes: List<DanceClass>,
    user: UserProfile?,
    isLoading: Boolean,
    homeViewModel: HomeViewModel,
    classRepository: ClassRepository,
    profileRepository: ProfileRepository,
    isGuest: Boolean = false,
    onRequireLogin: () -> Unit = {},
    onNotificationClick: () -> Unit,
    onAddClassClick: () -> Unit,
    onProfileClick: () -> Unit,
    onPlaylistClick: () -> Unit,
    onSearchClick: () -> Unit,
    favoriteClassIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    navController: NavController,
    onPublisherClick: (String) -> Unit,
    onLogoutClick: () -> Unit,
    onSearchUsersClick: () -> Unit
) {
    var selectedFeedTab by rememberSaveable { mutableIntStateOf(0) }
    var onlyFreeEvents by rememberSaveable { mutableStateOf(false) }
    val showEvents = selectedFeedTab == 2 && !isGuest
    val events = homeViewModel.eventFeed
    val eventsLoading = events.isLoading || events.onlyFree != onlyFreeEvents

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(showEvents, onlyFreeEvents) {
        if (showEvents) homeViewModel.loadEvents(onlyFreeEvents)
    }

    // Hasta 2 disciplinas favoritas del usuario
    val favoriteDisciplines = remember(user?.favoriteStyles) {
        (user?.favoriteStyles ?: emptyList())
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(2)
    }

    // Filtros de la barra lateral (solo disciplina, dificultad y fecha)
    var selectedFilterDiscipline by remember { mutableStateOf("Todos") }
    var selectedFilterDifficulty by remember { mutableStateOf("Todos") }
    var selectedDateFilter by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val disciplineFilters = remember { listOf("Todos") + ArtDisciplines.all.map { it.name } }
    val difficultyFilters = remember { listOf("Todos", "Principiante", "Intermedio", "Avanzado", "MasterClass") }

    var showNotificationsPanel by remember { mutableStateOf(false) }
    val notifications = remember { getMockNotifications() }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var guestPromptFeature by remember { mutableStateOf<String?>(null) }

    var selectedClass by remember { mutableStateOf<DanceClass?>(null) }

    fun openDestination(destination: FeedDestination, open: () -> Unit) {
        val requiredAction = destination.requiredAccountAction(isGuest)
        if (requiredAction == null) open() else guestPromptFeature = requiredAction
    }

    val gridState = rememberLazyStaggeredGridState()
    val eventGridState = key(onlyFreeEvents) { rememberLazyStaggeredGridState() }
    val isTopBarVisible by remember { mutableStateOf(true) }

    val calendar = Calendar.getInstance()
    val initialYear = calendar.get(Calendar.YEAR)
    val initialMonth = calendar.get(Calendar.MONTH)
    val initialDay = calendar.get(Calendar.DAY_OF_MONTH)

    val maxTopBarHeightPx = with(LocalDensity.current) { 96.dp.toPx() }
    var scrollOffset by remember { mutableFloatStateOf(0f) }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                scrollOffset = (scrollOffset + available.y * -1f).coerceIn(0f, maxTopBarHeightPx)
                return Offset.Zero
            }
        }
    }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = if (showEvents) eventsLoading else isLoading,
        onRefresh = {
            if (showEvents) homeViewModel.loadEvents(onlyFreeEvents) else homeViewModel.loadClasses()
        }
    )

    fun openClassDetail(danceClass: DanceClass) {
        if (!danceClass.id.isNullOrEmpty()) selectedClass = danceClass
    }

    val loadedPublications = classes.toList()
    val displayedClasses = remember(
        loadedPublications,
        isGuest,
        selectedFeedTab,
        favoriteDisciplines,
        selectedFilterDiscipline,
        selectedFilterDifficulty,
        selectedDateFilter,
        events,
    ) {
        if (showEvents) {
            events.publications
        } else if (selectedFeedTab == 0 || isGuest) {
            loadedPublications.filter { danceClass ->
                val effectiveDiscipline = resolveEffectiveDiscipline(danceClass)
                val disciplineMatch =
                    selectedFilterDiscipline == "Todos" ||
                            effectiveDiscipline.equals(selectedFilterDiscipline, ignoreCase = true)

                val difficultyMatch =
                    selectedFilterDifficulty == "Todos" ||
                            danceClass.difficulty == selectedFilterDifficulty

                val dateMatch = selectedDateFilter == null || danceClass.date == selectedDateFilter

                (!isGuest || !danceClass.isEvent) && disciplineMatch && difficultyMatch && dateMatch
            }
        } else {
            if (favoriteDisciplines.isEmpty()) {
                emptyList()
            } else {
                val buckets = favoriteDisciplines.map { fav ->
                    loadedPublications.filter { c ->
                        resolveEffectiveDiscipline(c).equals(fav, ignoreCase = true)
                    }.toMutableList()
                }

                val interleaved = mutableListOf<DanceClass>()
                var addedAny = true
                while (addedAny) {
                    addedAny = false
                    for (bucket in buckets) {
                        if (bucket.isNotEmpty()) {
                            interleaved.add(bucket.removeAt(0))
                            addedAny = true
                        }
                    }
                }
                interleaved
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(300.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surface
            ) {
                BackHandler(enabled = drawerState.isOpen) {
                    scope.launch { drawerState.close() }
                }

                Column(
                    modifier = Modifier
                        .padding(vertical = 16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // --- 1. ENCABEZADO Y PERFIL ---
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        KonectArtLogo(width = 124.dp)
                        Spacer(modifier = Modifier.height(3.dp))
                    }

                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                Icons.Filled.AccountCircle,
                                contentDescription = "Perfil",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        label = { Text("Mi Perfil", fontWeight = FontWeight.SemiBold) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            if (isGuest) {
                                guestPromptFeature = "ver tu perfil"
                            } else {
                                onProfileClick()
                            }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp))

                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Filtrar clases",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.semantics { heading() }
                        )
                        FeedFilterMenu("Disciplina", selectedFilterDiscipline, disciplineFilters) {
                            selectedFilterDiscipline = it
                            selectedFeedTab = 0
                        }
                        FeedFilterMenu("Dificultad", selectedFilterDifficulty, difficultyFilters) {
                            selectedFilterDifficulty = it
                            selectedFeedTab = 0
                        }
                        Column {
                            Text("Fecha", style = MaterialTheme.typography.labelMedium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(
                                    onClick = { showDatePicker = true },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.CalendarMonth, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(selectedDateFilter ?: "Cualquier fecha")
                                }
                                if (selectedDateFilter != null) {
                                    IconButton(onClick = { selectedDateFilter = null }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Quitar filtro de fecha")
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp, horizontal = 16.dp))

                    // --- 3. OPCIONES ADICIONALES ---
                    val moreOptions = if (isGuest) {
                        listOf("Configuración", "Buscar usuarios", "Conócenos", "Iniciar sesión")
                    } else {
                        listOf("Configuración", "Buscar usuarios", "Conócenos", "Cerrar sesión")
                    }
                    val optionIcons = mapOf(
                        "Configuración" to Icons.Filled.Settings,
                        "Buscar usuarios" to Icons.Filled.Search,
                        "Conócenos" to Icons.Filled.Info,
                        "Cerrar sesión" to Icons.Filled.ExitToApp,
                        "Iniciar sesión" to Icons.Filled.AccountCircle,
                    )

                    moreOptions.forEach { option ->
                        NavigationDrawerItem(
                            icon = {
                                Icon(
                                    optionIcons[option] ?: Icons.Filled.ArrowRight,
                                    contentDescription = option,
                                    tint = if (option == "Cerrar sesión") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            label = {
                                Text(
                                    option,
                                    fontWeight = FontWeight.Normal,
                                    color = if (option == "Cerrar sesión") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            selected = false,
                            onClick = {
                                scope.launch { drawerState.close() }
                                when (option) {
                                    "Buscar usuarios" -> {
                                        if (isGuest) {
                                            guestPromptFeature = "buscar usuarios"
                                        } else {
                                            onSearchUsersClick()
                                        }
                                    }
                                    "Conócenos" -> {
                                        val instagramUri = Uri.parse("https://www.instagram.com/yeyocenteno")
                                        val intent = Intent(Intent.ACTION_VIEW, instagramUri)
                                        try {
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Log.e("DRAWER_NAVIGATION", "No se pudo abrir Instagram.")
                                        }
                                    }
                                    "Cerrar sesión" -> showLogoutDialog = true
                                    "Iniciar sesión" -> onRequireLogin()
                                    else -> Unit
                                }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                            colors = NavigationDrawerItemDefaults.colors(
                                unselectedContainerColor = Color.Transparent,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        },
        content = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pullRefresh(pullRefreshState)
            ) {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    modifier = Modifier
                        .nestedScroll(nestedScrollConnection),
                    topBar = {
                        AnimatedVisibility(
                            visible = isTopBarVisible,
                            enter = slideInVertically { -it },
                            exit = slideOutVertically { -it }
                        ) {
                            TopAppBar(
                                modifier = Modifier.height(96.dp),
                                title = {
                                    KonectArtLogo(width = 124.dp)
                                },
                                navigationIcon = {
                                    IconButton(
                                        onClick = {
                                            scope.launch {
                                                if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Filled.Menu, contentDescription = "Menú")
                                    }
                                },
                                actions = {
                                    IconButton(
                                        onClick = {
                                            if (isGuest) {
                                                guestPromptFeature = "ver notificaciones"
                                            } else {
                                                showNotificationsPanel = true
                                                onNotificationClick()
                                            }
                                        }
                                    ) {
                                        Box {
                                            Icon(
                                                Icons.Rounded.NotificationsNone,
                                                contentDescription = "Notificaciones"
                                            )
                                            if (!isGuest && notifications.any { !it.isRead }) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .background(MaterialTheme.colorScheme.error, CircleShape)
                                                        .align(Alignment.TopEnd)
                                                )
                                            }
                                        }
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                            )
                        }
                    },
                    bottomBar = {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                            NavigationBarItem(
                                selected = false,
                                onClick = { openDestination(FeedDestination.SEARCH, onSearchClick) },
                                icon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                label = { Text("Búsqueda", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                            NavigationBarItem(
                                selected = false,
                                onClick = { openDestination(FeedDestination.MUSIC, onPlaylistClick) },
                                icon = { Icon(Icons.Outlined.LibraryMusic, contentDescription = null) },
                                label = { Text("Música") }
                            )
                            NavigationBarItem(
                                selected = false,
                                onClick = {
                                    if (isGuest) {
                                        guestPromptFeature = "crear publicaciones"
                                    } else {
                                        onAddClassClick()
                                    }
                                },
                                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                                label = { Text("Crear") }
                            )
                            NavigationBarItem(
                                selected = false,
                                onClick = {
                                    if (isGuest) {
                                        guestPromptFeature = "ver tu perfil"
                                    } else {
                                        onProfileClick()
                                    }
                                },
                                icon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                                label = { Text("Perfil") }
                            )
                        }
                    }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(padding)
                    ) {
                        // --- PESTAÑAS DEL FEED ---
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf("Explorar", "Para ti", "Eventos").forEachIndexed { index, tabTitle ->
                                    val isSelected = (if (isGuest) 0 else selectedFeedTab) == index
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .clickable {
                                                when (index) {
                                                    1 -> openDestination(FeedDestination.PERSONALIZED) { selectedFeedTab = index }
                                                    2 -> openDestination(FeedDestination.EVENTS) { selectedFeedTab = index }
                                                    else -> selectedFeedTab = index
                                                }
                                            }
                                            .padding(vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = tabTitle,
                                            fontSize = 15.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(36.dp)
                                                .height(3.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        )
                                    }
                                }
                            }
                        }

                        if (!isGuest && selectedFeedTab == 1 && favoriteDisciplines.isNotEmpty()) {
                            Text(
                                text = favoriteDisciplines.joinToString(" · "),
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (showEvents) {
                            FilterChip(
                                selected = onlyFreeEvents,
                                onClick = { onlyFreeEvents = !onlyFreeEvents },
                                label = { Text("Solo gratuitos") },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            )
                        }

                        if ((showEvents && eventsLoading) || (!showEvents && isLoading && classes.isEmpty())) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            }
                        } else if (showEvents && events.hasError) {
                            Column(
                                Modifier.fillMaxSize().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text("No se pudieron cargar los eventos.")
                                TextButton(onClick = { homeViewModel.loadEvents(onlyFreeEvents) }) {
                                    Text("Reintentar")
                                }
                            }
                        } else if (!isGuest && selectedFeedTab == 1 && favoriteDisciplines.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Personaliza tu \"Para ti\"",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Elige hasta 2 disciplinas favoritas en tu perfil para ver publicaciones afines a tus gustos.",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = {
                                        if (isGuest) {
                                            guestPromptFeature = "configurar tus disciplinas favoritas"
                                        } else {
                                            onProfileClick()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Ir a mi perfil")
                                }
                            }
                        } else if (displayedClasses.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when {
                                        showEvents && onlyFreeEvents -> "No hay eventos gratuitos."
                                        showEvents -> "No hay eventos publicados."
                                        selectedFeedTab == 1 -> "Aún no hay publicaciones para tus disciplinas elegidas."
                                        else -> "No hay clases que coincidan con los filtros."
                                    },
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            LazyVerticalStaggeredGrid(
                                state = if (showEvents) eventGridState else gridState,
                                columns = StaggeredGridCells.Fixed(2),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalItemSpacing = 12.dp
                            ) {
                                items(
                                    items = displayedClasses,
                                    key = { it.id ?: "${it.title}_${it.date}_${it.hashCode()}" }
                                ) { danceClass ->
                                    val resolvedDiscipline = resolveEffectiveDiscipline(danceClass)
                                        .ifBlank { "Arte" }
                                    val resolvedSubdiscipline = danceClass.subdiscipline?.takeIf { it.isNotBlank() }
                                    val disciplineColor = disciplineAccent(resolvedDiscipline)

                                    val formattedSchedule = danceClass.scheduleLabel()

                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { openClassDetail(danceClass) },
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.surface
                                            ),
                                            border = if (!isGuest && selectedFeedTab == 1) {
                                                BorderStroke(0.6.dp, disciplineColor.copy(alpha = 0.14f))
                                            } else {
                                                null
                                            },
                                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                                            shape = RoundedCornerShape(16.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalAlignment = Alignment.Start
                                            ) {
                                                PublicationImage(
                                                    imageUrl = danceClass.imageUrl,
                                                    contentDescription = danceClass.title,
                                                    modifier = Modifier.fillMaxWidth().height(160.dp),
                                                    placeholderIcon = disciplineMinimalIcon(resolvedDiscipline),
                                                    accent = disciplineColor,
                                                )

                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(12.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(disciplineColor.copy(alpha = 0.10f))
                                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(6.dp)
                                                                .clip(CircleShape)
                                                                .background(disciplineColor)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = resolvedDiscipline,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 11.sp,
                                                            maxLines = 1
                                                        )
                                                    }

                                                    if (resolvedSubdiscipline != null) {
                                                        Text(
                                                            text = resolvedSubdiscipline,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            fontSize = 11.sp,
                                                            maxLines = 1,
                                                            modifier = Modifier.padding(top = 2.dp, start = 2.dp)
                                                        )
                                                    }

                                                    Spacer(modifier = Modifier.height(6.dp))

                                                    Text(
                                                        text = danceClass.title ?: "Sin título",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 15.sp,
                                                        lineHeight = 19.sp,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 2
                                                    )

                                                    Spacer(modifier = Modifier.height(4.dp))

                                                    danceClass.cardDateLabel()?.let { day ->
                                                        Text(
                                                            text = day,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            fontSize = 12.sp,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }

                                                    if (danceClass.isEvent) {
                                                        danceClass.priceLabel()?.let { price ->
                                                            Text(price, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }

                                                    if (formattedSchedule != null) {
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(
                                                                imageVector = Icons.Filled.Schedule,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(13.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text(
                                                                text = formattedSchedule,
                                                                color = MaterialTheme.colorScheme.primary,
                                                                fontWeight = FontWeight.Medium,
                                                                fontSize = 12.sp,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        if (danceClass.isEvent) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(8.dp)
                                                    .size(28.dp)
                                                    .background(MaterialTheme.colorScheme.surface, CircleShape),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Event,
                                                    contentDescription = "Evento",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(15.dp),
                                                )
                                            }
                                        }

                                        val isFavorite = !isGuest && favoriteClassIds.contains(danceClass.id)

                                        IconButton(
                                            onClick = {
                                                if (isGuest) {
                                                    guestPromptFeature = "guardar clases en favoritos"
                                                    return@IconButton
                                                }
                                                val classId = danceClass.id
                                                if (!classId.isNullOrEmpty()) {
                                                    onToggleFavorite(classId)
                                                } else {
                                                    Log.e("FAVORITE_DEBUG", "ID de clase nulo o vacío.")
                                                }
                                            },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(8.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surface)
                                                .size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                                contentDescription = "Favorito",
                                                tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (!showEvents && classes.isNotEmpty()) {
                    PullRefreshIndicator(
                        refreshing = isLoading,
                        state = pullRefreshState,
                        backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }

                selectedClass?.let { publication ->
                    PublicationDetailSheet(
                        publication = publication,
                        navController = navController,
                        classRepository = classRepository,
                        profileRepository = profileRepository,
                        isFavorite = !isGuest && publication.id in favoriteClassIds,
                        onClose = { selectedClass = null },
                        onToggleFavorite = { classId ->
                            if (isGuest) guestPromptFeature = "guardar clases en favoritos"
                            else onToggleFavorite(classId)
                        },
                        onPublisherClick = { publisherId ->
                            if (isGuest) guestPromptFeature = "ver perfiles de creadores"
                            else onPublisherClick(publisherId)
                        },
                        onDeleteClass = { classId ->
                            if (isGuest) guestPromptFeature = "eliminar publicaciones"
                            else {
                                homeViewModel.deleteClass(classId)
                                selectedClass = null
                            }
                        }
                    )
                }

                NotificationPanel(
                    isVisible = showNotificationsPanel,
                    onClose = { showNotificationsPanel = false },
                    notifications = notifications
                )

                if (showDatePicker) {
                    val datePickerDialog = android.app.DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            selectedDateFilter = "%d-%02d-%02d".format(year, month + 1, dayOfMonth)
                            selectedFeedTab = 0
                            showDatePicker = false
                        },
                        initialYear,
                        initialMonth,
                        initialDay
                    )
                    datePickerDialog.setOnDismissListener { showDatePicker = false }
                    datePickerDialog.show()
                }

                guestPromptFeature?.let { feature ->
                    GuestAuthPromptDialog(
                        featureName = feature,
                        onLoginClick = onRequireLogin,
                        onDismiss = { guestPromptFeature = null }
                    )
                }
            }
        }
    )

    if (showLogoutDialog) {
        MinimalLogoutConfirmationDialog(
            onDismiss = { showLogoutDialog = false },
            onConfirm = {
                showLogoutDialog = false
                onLogoutClick()
            }
        )
    }
}

@Composable
fun MinimalLogoutConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        title = {
            Text(
                "¿Cerrar Sesión?",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 20.sp
            )
        },
        text = {
            Text(
                "Estás a punto de cerrar tu sesión. ¿Quieres confirmar?",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Cerrar Sesión", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Cancelar")
            }
        }
    )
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
    val coercedHeight = heightPx.coerceIn(
        with(LocalDensity.current) { minHeight.toPx() },
        with(LocalDensity.current) { maxHeight.toPx() }
    )
    val animatedHeight by animateDpAsState(targetValue = with(LocalDensity.current) { coercedHeight.toDp() })

    TopAppBar(
        modifier = Modifier.height(animatedHeight),
        title = titleContent,
        navigationIcon = navigationIcon,
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
    )
}

@Composable
fun GuestAuthPromptDialog(
    featureName: String,
    onLoginClick: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        title = {
            Text(
                text = "Cuenta requerida",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 20.sp
            )
        },
        text = {
            Text(
                text = "Inicia sesión o crea una cuenta para $featureName. Como invitado puedes explorar las clases disponibles.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onLoginClick()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Iniciar sesión", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Seguir explorando", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
fun NotificationPanel(isVisible: Boolean, onClose: () -> Unit, notifications: List<Any>) {
    // Se mantiene para compatibilidad de compilación si no se usa el panel externo
}
