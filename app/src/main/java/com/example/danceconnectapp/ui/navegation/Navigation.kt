package com.example.danceconnectapp.ui.navegation

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.data.model.GoogleLoginRequest
import com.example.danceconnectapp.data.remote.ApiService
import com.example.danceconnectapp.data.remote.RetrofitClient
import com.example.danceconnectapp.data.repository.AuthRepository
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.data.repository.FavoritesRepository
import com.example.danceconnectapp.data.repository.PlaylistRepository
import com.example.danceconnectapp.data.repository.ProfileRepository
import com.example.danceconnectapp.data.repository.UserSearchRepositoryImpl
import com.example.danceconnectapp.ui.screens.AddClassScreen
import com.example.danceconnectapp.ui.screens.DiscoverySearchScreen
import com.example.danceconnectapp.ui.screens.EmailRegistrationScreen
import com.example.danceconnectapp.ui.screens.PublicationDetailSheet
import com.example.danceconnectapp.ui.screens.FavoritesScreen
import com.example.danceconnectapp.ui.screens.HomeScreen
import com.example.danceconnectapp.ui.screens.InitialSetupScreen
import com.example.danceconnectapp.ui.screens.LoginScreen
import com.example.danceconnectapp.ui.screens.PlaylistScreen
import com.example.danceconnectapp.ui.screens.openSpotifyLink
import com.example.danceconnectapp.ui.screens.recommendedPlaylists
import com.example.danceconnectapp.ui.screens.ProfileScreen
import com.example.danceconnectapp.ui.screens.PublicProfileScreen
import com.example.danceconnectapp.ui.screens.SplashScreen
import com.example.danceconnectapp.ui.screens.UserSearchScreen
import com.example.danceconnectapp.ui.screens.editprofile.EditProfileScreen
import com.example.danceconnectapp.ui.viewmodel.UserSearchViewModel
import com.example.danceconnectapp.ui.viewmodel.UserSearchViewModelFactory
import com.example.danceconnectapp.viewmodel.HomeViewModel
import com.example.danceconnectapp.viewmodel.LoginViewModel
import com.example.danceconnectapp.viewmodel.PlaylistViewModel
import com.example.danceconnectapp.viewmodel.ProfileViewModel
import com.example.danceconnectapp.viewmodel.factory.HomeViewModelFactory
import com.example.danceconnectapp.viewmodel.factory.LoginViewModelFactory
import com.example.danceconnectapp.viewmodel.factory.PlaylistViewModelFactory
import com.example.danceconnectapp.viewmodel.factory.ProfileViewModelFactory
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

fun handleGoogleSignInSuccess(
    idToken: String?,
    apiService: ApiService,
    prefs: UserPrefs,
    scope: CoroutineScope,
    navController: NavController,
    context: Context
) {
    if (idToken == null) {
        Log.e("AuthFlow", "Token ID nulo después de un login exitoso. Fallo la secuencia.")
        return
    }

    scope.launch {
        try {
            val requestBody = GoogleLoginRequest(idToken = idToken)
            val response = apiService.loginWithGoogle(requestBody)

            if (response.isSuccessful) {
                val loginResponse = response.body()

                val backendToken = loginResponse?.accessToken
                if (!backendToken.isNullOrEmpty()) {
                    prefs.saveAuthToken(backendToken)
                    prefs.setGuestMode(false)
                    Log.d("AuthFlow", "Login exitoso. Token de Backend guardado.")
                    navController.navigate("home") { popUpTo("login") { inclusive = true } }
                }
            } else {
                Log.e("AuthFlow", "Error en login backend: ${response.code()}")
                Toast.makeText(context, "Error en el servidor de autenticación.", Toast.LENGTH_LONG).show()
            }

        } catch (e: Exception) {
            Log.e("AuthFlow", "Fallo de conexión de red")
            Toast.makeText(context, "Error de red: ¿Está Flask corriendo en la IP correcta?", Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // --- SETUP DE DEPENDENCIAS (Repositories y Factories) ---
    val prefs = remember { UserPrefs(context) }
    val apiService: ApiService = remember(context) {
        RetrofitClient.getApi(context)
    }

    // 2. Repositories
    val authRepository = remember { AuthRepository(prefs) }
    val playlistRepository = remember { PlaylistRepository(prefs) }
    val profileRepository = remember { ProfileRepository(prefs) }
    val classRepository = remember { ClassRepository(prefs) }
    val favoritesRepository = remember { FavoritesRepository() }

    // 3. Factories
    val loginFactory = remember { LoginViewModelFactory(authRepository) }
    val playlistFactory = remember { PlaylistViewModelFactory(playlistRepository) }
    val profileFactory = remember { ProfileViewModelFactory(profileRepository) }
    val homeFactory = remember {
        HomeViewModelFactory(
            classRepository,
            profileRepository,
            favoritesRepository
        )
    }

    // 4. Configuración de Google Sign-In (GSO)
    val gso = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("218260974204-gbpikgf59e0se9a7v606cukt0qj8sq28.apps.googleusercontent.com")
            .requestEmail()
            .build()
    }

    val profileViewModel: ProfileViewModel = viewModel(factory = profileFactory)
    val user by profileViewModel.user.collectAsState()

    val googleSignInClient = remember { GoogleSignIn.getClient(context, gso) }

    // HomeViewModel instanciado a nivel superior
    val homeViewModel: HomeViewModel = viewModel(factory = homeFactory)

    // Estado compartido de favoritos (Fuente Única de Verdad)
    val favoriteClassIds by homeViewModel.favoriteClassIds

    // Estado de modo invitado
    val isGuest by prefs.isGuestFlow.collectAsState(initial = false)

    NavHost(navController = navController, startDestination = "splash") {

        // 1. Splash Screen
        composable("splash") {
            SplashScreen(
                onTimeout = { isLoggedIn ->
                    if (isLoggedIn) {
                        navController.navigate("home") { popUpTo("splash") { inclusive = true } }
                    } else {
                        navController.navigate("login") { popUpTo("splash") { inclusive = true } }
                    }
                }
            )
        }

        // 2. Login Screen
        composable("login") {
            val loginViewModel: LoginViewModel = viewModel(factory = loginFactory)

            val googleSignInLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) { result ->
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                try {
                    val account = task.getResult(ApiException::class.java)
                    val idToken = account?.idToken

                    if (idToken != null) {
                        loginViewModel.loginWithGoogle(
                            idToken = idToken,
                            onSuccess = { isNewUser ->
                                scope.launch {
                                    prefs.setGuestMode(false)
                                }
                                if (isNewUser) {
                                    navController.navigate("initial_setup") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                } else {
                                    navController.navigate("home") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            }
                        )
                    }
                } catch (e: ApiException) {
                    Log.e("AuthFlow", "Error en Google Sign-In: ${e.statusCode}")
                }
            }

            LaunchedEffect(loginViewModel.error) {
                loginViewModel.error?.let {
                    Toast.makeText(context, "Error de servidor: $it", Toast.LENGTH_LONG).show()
                }
            }

            LoginScreen(
                onGoogleSignIn = {
                    val signInIntent = googleSignInClient.signInIntent
                    googleSignInLauncher.launch(signInIntent)
                },
                onGuestSignIn = {
                    scope.launch {
                        prefs.setGuestMode(true)
                        navController.navigate("home") { popUpTo("login") { inclusive = true } }
                    }
                },
                onRegister = { navController.navigate("email_registration") }
            )
        }

        composable("email_registration") {
            EmailRegistrationScreen(onBack = { navController.popBackStack() })
        }

        // 3. Home Screen
        composable("home") {
            val classes = homeViewModel.classes
            val isLoading by homeViewModel.isLoading
            val error by homeViewModel.error
            val currentUser by profileViewModel.user.collectAsState()

            val navBackStackEntry by navController.currentBackStackEntryAsState()

            LaunchedEffect(Unit) {
                if (classes.isEmpty()) homeViewModel.loadClasses()
            }

            LaunchedEffect(navBackStackEntry, isGuest) {
                if (!isGuest && navBackStackEntry?.destination?.route == "home") {
                    profileViewModel.loadUserProfile()
                }
            }

            if (error != null) {
                Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            }

            HomeScreen(
                classes = classes,
                user = if (isGuest) null else currentUser,
                isLoading = isLoading,
                homeViewModel = homeViewModel,
                classRepository = classRepository,
                profileRepository = profileRepository,
                isGuest = isGuest,
                onRequireLogin = {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = false }
                    }
                },
                onNotificationClick = { },
                onAddClassClick = { navController.navigate("add_class") },
                onProfileClick = { navController.navigate("profile") },
                onPlaylistClick = { navController.navigate("playlists") },
                onSearchClick = { navController.navigate("discovery_search") },
                favoriteClassIds = if (isGuest) emptySet() else favoriteClassIds,
                onToggleFavorite = homeViewModel::toggleFavorite,
                navController = navController,
                onPublisherClick = { publisherId ->
                    if (!isGuest && currentUser?.id == publisherId) {
                        navController.navigate("profile")
                    } else {
                        navController.navigate("public_profile/$publisherId")
                    }
                },
                onLogoutClick = {
                    scope.launch {
                        prefs.clearAuthData()
                        navController.navigate("login") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                },
                onSearchUsersClick = {
                    navController.navigate("user_search_route")
                }
            )
        }

        composable("discovery_search") {
            val loadedPublications = homeViewModel.classes.toList()
            val loadedEvents = homeViewModel.eventFeed.publications
            val publications = remember(loadedPublications, loadedEvents) {
                (loadedPublications + loadedEvents).filter { !it.id.isNullOrBlank() }.distinctBy { it.id }
            }
            val isLoading by homeViewModel.isLoading
            val loadError by homeViewModel.error
            val accountRepository = remember(apiService) { UserSearchRepositoryImpl(apiService) }
            var selectedPublication by remember { mutableStateOf<DanceClass?>(null) }

            fun openProfile(userId: String) {
                if (user?.id == userId) navController.navigate("profile")
                else navController.navigate("public_profile/$userId")
            }

            DiscoverySearchScreen(
                publications = publications,
                publicationsLoading = isLoading,
                publicationsError = loadError != null,
                onRetryPublications = homeViewModel::loadClasses,
                searchAccounts = accountRepository::searchUsersByUsername,
                onBack = { navController.popBackStack() },
                onPersonSelected = ::openProfile,
                onPublicationSelected = { selectedPublication = it }
            )
            selectedPublication?.let { publication ->
                PublicationDetailSheet(
                    publication = publication,
                    navController = navController,
                    classRepository = classRepository,
                    profileRepository = profileRepository,
                    isFavorite = publication.id in favoriteClassIds,
                    onClose = { selectedPublication = null },
                    onToggleFavorite = homeViewModel::toggleFavorite,
                    onPublisherClick = { userId ->
                        selectedPublication = null
                        openProfile(userId)
                    },
                    onDeleteClass = { classId ->
                        selectedPublication = null
                        homeViewModel.deleteClass(classId)
                    }
                )
            }
        }

        // 4. Playlists
        composable(
            route = "playlists",
            enterTransition = { slideInVertically(initialOffsetY = { it }, animationSpec = tween(700)) + fadeIn(tween(700)) },
            exitTransition = { fadeOut(tween(700)) },
            popExitTransition = { slideOutVertically(targetOffsetY = { it }, animationSpec = tween(700)) + fadeOut(tween(700)) }
        ) {
            val playlistViewModel: PlaylistViewModel = viewModel(factory = playlistFactory)
            val playlists = playlistViewModel.playlists
            val query = playlistViewModel.currentQuery
            val isLoading = playlistViewModel.loading
            val error = playlistViewModel.error

            val loadedPublications = homeViewModel.classes.toList()
            val loadedEvents = homeViewModel.eventFeed.publications
            val recommendations = remember(loadedPublications, loadedEvents) {
                (loadedPublications + loadedEvents).recommendedPlaylists()
            }

            PlaylistScreen(
                recommendations = recommendations,
                playlists = playlists,
                currentQuery = query,
                isLoading = isLoading,
                error = error,
                onQueryChanged = playlistViewModel::onQueryChanged,
                onBackClick = { navController.popBackStack() },
                onPlaylistClicked = { context.openSpotifyLink(it) }
            )
        }

        // 5. Profile
        composable(
            route = "profile",
            enterTransition = { slideInHorizontally(initialOffsetX = { fullWidth -> fullWidth }, animationSpec = tween(500)) + fadeIn(tween(500)) },
            popExitTransition = { slideOutHorizontally(targetOffsetX = { fullWidth -> fullWidth }, animationSpec = tween(500)) + fadeOut(tween(500)) },
            exitTransition = { slideOutHorizontally(targetOffsetX = { fullWidth -> -fullWidth }, animationSpec = tween(500)) + fadeOut(tween(500)) },
            popEnterTransition = { slideInHorizontally(initialOffsetX = { fullWidth -> -fullWidth }, animationSpec = tween(500)) + fadeIn(tween(500)) }
        ) {
            ProfileScreen(
                viewModel = profileViewModel,
                isGuest = isGuest,
                onRequireLogin = {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = false }
                    }
                },
                onEditProfileClick = {
                    navController.navigate("edit_profile")
                },
                onLogoutSuccess = {
                    navController.navigate("login") { popUpTo("home") { inclusive = true } }
                },
                onNavigateToFavorites = {
                    navController.navigate("favorites")
                },
                navController = navController,
                classRepository = classRepository,
                profileRepository = profileRepository,
                favoriteClassIds = favoriteClassIds,
                onToggleFavorite = homeViewModel::toggleFavorite,
                onPublisherClick = { publisherId ->
                    if (!isGuest && user?.id == publisherId) {
                        navController.navigate("profile")
                    } else {
                        navController.navigate("public_profile/$publisherId")
                    }
                },
                onDeleteClass = homeViewModel::deleteClass
            )
        }

        // 6. Add Class
        composable(
            route = "add_class",
            enterTransition = { slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(400)) },
            popExitTransition = { slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(400)) }
        ) {
            val publishError = remember { mutableStateOf<String?>(null) }
            AddClassScreen(
                isPublishing = homeViewModel.isPublishing,
                publishError = publishError.value,
                onClassCreated = { newClass ->
                    publishError.value = null
                    homeViewModel.createClass(newClass, onError = { publishError.value = it }) { published ->
                        val message = if (published.postType == "event") "Evento publicado." else "Clase publicada."
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        navController.popBackStack()
                    }
                },
                onDismiss = { navController.popBackStack() },
            )
        }

        // 7. Ruta de Clases Favoritas
        composable(
            route = "favorites",
            enterTransition = { slideInVertically(initialOffsetY = { it }, animationSpec = tween(500)) + fadeIn(tween(500)) },
            popExitTransition = { slideOutVertically(targetOffsetY = { it }, animationSpec = tween(500)) + fadeOut(tween(500)) }
        ) {
            val favoriteClasses = homeViewModel.favoriteClassesList

            FavoritesScreen(
                favoriteClasses = favoriteClasses,
                onBackClick = { navController.popBackStack() },
                onClassClick = { },
                navController = navController,
                favoriteClassIds = favoriteClassIds,
                onToggleFavorite = homeViewModel::toggleFavorite,
                onDeleteClass = homeViewModel::deleteClass,
                classRepository = classRepository,
                profileRepository = profileRepository
            )
        }

        // 8. Initial Setup Screen (Username/styles)
        composable("initial_setup") {
            InitialSetupScreen(
                authRepository = authRepository,
                onSetupComplete = {
                    navController.navigate("home") { popUpTo("initial_setup") { inclusive = true } }
                }
            )
        }

        // 9. Public Profile Screen
        composable(
            route = "public_profile/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")

            if (userId.isNullOrEmpty()) {
                Toast.makeText(context, "Error: ID de usuario no proporcionado.", Toast.LENGTH_SHORT).show()
                navController.popBackStack()
            } else {
                PublicProfileScreen(
                    userId = userId,
                    apiService = apiService,
                    navController = navController,
                    classRepository = classRepository,
                    profileRepository = profileRepository,
                    favoriteClassIds = favoriteClassIds,
                    onToggleFavorite = homeViewModel::toggleFavorite,
                    onPublisherClick = { publisherId ->
                        if (!isGuest && user?.id == publisherId) {
                            navController.navigate("profile")
                        } else {
                            navController.navigate("public_profile/$publisherId")
                        }
                    },
                    onDeleteClass = homeViewModel::deleteClass
                )
            }
        }

        // 10. Búsqueda de Usuarios
        composable(route = "user_search_route") {
            val userSearchViewModel: UserSearchViewModel = viewModel(factory = UserSearchViewModelFactory)

            UserSearchScreen(
                viewModel = userSearchViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onUserSelected = { userId ->
                    navController.navigate("public_profile/$userId")
                }
            )
        }

        // 11. Editar Perfil
        composable("edit_profile") {
            EditProfileScreen(
                navController = navController,
                viewModel = profileViewModel
            )
        }
    }
}