package com.example.danceconnectapp.ui.navegation

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.remote.RetrofitClient
import com.example.danceconnectapp.data.repository.AuthRepository
import com.example.danceconnectapp.data.repository.PlaylistRepository
import com.example.danceconnectapp.data.repository.ProfileRepository
// 🔥 IMPORTAR REPOSITORIO DE CLASES
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.ui.screens.HomeScreen
import com.example.danceconnectapp.ui.screens.ProfileScreen
import com.example.danceconnectapp.ui.screens.AddClassScreen
import com.example.danceconnectapp.ui.screens.LoginScreen
import com.example.danceconnectapp.ui.screens.SplashScreen
import com.example.danceconnectapp.ui.screens.PlaylistScreen
import com.example.danceconnectapp.viewmodel.LoginViewModel
import com.example.danceconnectapp.viewmodel.PlaylistViewModel
import com.example.danceconnectapp.viewmodel.ProfileViewModel
// 🔥 IMPORTAR VIEWMODEL DE HOME
import com.example.danceconnectapp.viewmodel.HomeViewModel
import com.example.danceconnectapp.viewmodel.factory.LoginViewModelFactory
import com.example.danceconnectapp.viewmodel.factory.PlaylistViewModelFactory
import com.example.danceconnectapp.viewmodel.factory.ProfileViewModelFactory
// 🔥 IMPORTAR FACTORY DE HOME
import com.example.danceconnectapp.viewmodel.factory.HomeViewModelFactory
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import com.example.danceconnectapp.data.model.GoogleLoginRequest
import com.example.danceconnectapp.data.remote.ApiService
import com.example.danceconnectapp.data.repository.FavoritesRepository
import com.example.danceconnectapp.ui.screens.FavoritesScreen
import com.example.danceconnectapp.ui.screens.InitialSetupScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.danceconnectapp.ui.screens.PublicProfileScreen
import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.ui.screens.ClassDetailContent
import com.example.danceconnectapp.ui.screens.UserSearchScreen
import com.example.danceconnectapp.ui.screens.classdetail.ClassDetailViewModel
import com.example.danceconnectapp.ui.screens.classdetail.ClassDetailViewModelFactory
import com.example.danceconnectapp.ui.screens.editprofile.EditProfileScreen
import com.example.danceconnectapp.ui.viewmodel.UserSearchViewModel
import com.example.danceconnectapp.ui.viewmodel.UserSearchViewModelFactory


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
                    Log.d("AuthFlow", "Login exitoso. Token de Backend guardado.")
                    navController.navigate("home") { popUpTo("login") { inclusive = true } }
                }
            } else {
                Log.e("AuthFlow", "Error en login backend: ${response.code()}")
                Toast.makeText(context, "Error en el servidor de autenticación.", Toast.LENGTH_LONG).show()
            }

        } catch (e: Exception) {
            Log.e("AuthFlow", "Fallo de conexión de red", e)
            Toast.makeText(context, "Error de red: ¿Está Flask corriendo en la IP correcta?", Toast.LENGTH_LONG).show()}
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope ()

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
            favoritesRepository // <-- PASAR FavoritesRepository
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

    // 🔥 HomeViewModel instanciado a nivel superior
    val homeViewModel: HomeViewModel = viewModel(factory = homeFactory)

    // ⭐️ ESTADO COMPARTIDO DE FAVORITOS (Fuente Única de Verdad)
    val favoriteClassIds by homeViewModel.favoriteClassIds

    val launchSpotify: (String) -> Unit = { playlistUri ->
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(playlistUri))
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e("SpotifyOpen", "Error al intentar abrir Spotify con URI: $playlistUri", e)
        }
    }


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
                    // ... (manejo de error de Google API)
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
                    navController.navigate("home") { popUpTo("login") { inclusive = true } }
                }
            )
        }

        // 3. Home Screen
        composable("home") {
            // ViewModels
            // Usamos el homeViewModel instanciado arriba
            val profileViewModel: ProfileViewModel = viewModel(factory = profileFactory)

            // Estados
            val classes = homeViewModel.classes
            val isLoading by homeViewModel.isLoading
            val error by homeViewModel.error
            val user by profileViewModel.user.collectAsState()

            // Cargar datos iniciales
            LaunchedEffect(Unit) {
                if (classes.isEmpty()) homeViewModel.loadClasses()
                profileViewModel.loadUserProfile() // Asegura que 'user' se cargue para la comparación de ID
                // homeViewModel.loadFavorites() // No es necesario llamar aquí, se llama en el init del VM
            }

            if (error != null) {
                Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            }

            HomeScreen(
                classes = classes,
                user = user,
                isLoading = isLoading,
                homeViewModel = homeViewModel,
                classRepository = classRepository,
                onNotificationClick = { },
                onAddClassClick = { navController.navigate("add_class") },
                onProfileClick = { navController.navigate("profile") },
                onPlaylistClick = { navController.navigate("playlists") },
                favoriteClassIds = favoriteClassIds,
                // 🔥 SÓLO LLAMAMOS AL VIEWMODEL
                onToggleFavorite = homeViewModel::toggleFavorite,
                navController = navController,
                onPublisherClick = { publisherId ->
                    Log.d("NavClick", "Mi ID (User.id): ${user?.id}")
                    Log.d("NavClick", "ID Publicador: $publisherId")
                    if (user?.id == publisherId) {
                        navController.navigate("profile")
                    } else {
                        navController.navigate("public_profile/$publisherId")
                    }
                },
                onLogoutClick = {
                    // Llama a la función logout del ProfileViewModel y le pasa la navegación de éxito.
                    // ASUME que el ProfileViewModel está disponible y tiene el método logout.
                    // profileViewModel.logout(onSuccess = { navController.navigate("login_route") })

                    // OPCIÓN SIMPLE (si la lógica de logout está centralizada):
                    navController.navigate("login_route") // Navega a la ruta de inicio de sesión
                },

                // 🔥 NUEVO CALLBACK: BÚSQUEDA DE USUARIOS
                onSearchUsersClick = {
                    navController.navigate("user_search_route") // Navega a la nueva pantalla de búsqueda
                }
            )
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

            PlaylistScreen(
                playlists = playlists,
                currentQuery = query,
                isLoading = isLoading,
                error = error,
                onQueryChanged = playlistViewModel::onQueryChanged,
                onBackClick = { navController.popBackStack() },
                onPlaylistClicked = launchSpotify // ✅ Ahora existe
            )
        }

        // 5. Profile
        composable(
            route = "profile",
            enterTransition = { slideInHorizontally (initialOffsetX = { fullWidth -> fullWidth }, animationSpec = tween(500)) + fadeIn(tween(500)) },
            popExitTransition = { slideOutHorizontally (targetOffsetX = { fullWidth -> fullWidth }, animationSpec = tween(500)) + fadeOut(tween(500)) },
            exitTransition = { slideOutHorizontally(targetOffsetX = { fullWidth -> -fullWidth }, animationSpec = tween(500)) + fadeOut(tween(500)) },
            popEnterTransition = { slideInHorizontally(initialOffsetX = { fullWidth -> -fullWidth }, animationSpec = tween(500)) + fadeIn(tween(500)) }
        ) {
            val profileViewModel: ProfileViewModel = viewModel(factory = profileFactory)

            ProfileScreen(
                viewModel = profileViewModel,
                onEditProfileClick = {
                    navController.navigate("edit_profile") // 🔥 CAMBIO AQUÍ
                },
                onLogoutSuccess = {
                    navController.navigate("login") { popUpTo("home") { inclusive = true } }
                },
                onNavigateToFavorites = {
                    navController.navigate("favorites")
                },
                // 🔥 PASAR ESTOS NUEVOS ARGUMENTOS
                navController = navController,
                classRepository = classRepository,
                profileRepository = profileRepository,
                favoriteClassIds = favoriteClassIds, // El estado que se lee del HomeViewModel
                onToggleFavorite = homeViewModel::toggleFavorite, // La función del HomeViewModel
                onPublisherClick = { publisherId ->
                    // Lógica de navegación a public_profile
                    // ...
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
            // 🔥 OBTENEMOS EL VIEWMODEL DEL HOME PARA GUARDAR LA CLASE
            // Esto es crucial para que la lista se recargue al guardar
            // Usamos el homeViewModel instanciado arriba

            AddClassScreen(
                onClassCreated = { newClass ->
                    homeViewModel.createClass(newClass) {
                        Toast.makeText(context, "Clase publicada con éxito!", Toast.LENGTH_SHORT).show()
                        navController.popBackStack()
                    }
                },
                onDismiss = {
                    navController.popBackStack()
                }
            )
        }
        // ⭐️ 7. RUTA DE CLASES FAVORITAS
        composable(
            route = "favorites",
            enterTransition = { slideInVertically(initialOffsetY = { it }, animationSpec = tween(500)) + fadeIn(tween(500)) },
            popExitTransition = { slideOutVertically(targetOffsetY = { it }, animationSpec = tween(500)) + fadeOut(tween(500)) }
        ) {
            // Usamos el homeViewModel instanciado arriba
            val favoriteClasses = homeViewModel.favoriteClassesList

            FavoritesScreen(
                favoriteClasses = favoriteClasses,
                onBackClick = { navController.popBackStack() },
                onClassClick = { danceClass ->
                    // navegar a detalle si quieres
                },
                navController = navController,
                favoriteClassIds = favoriteClassIds,
                // 🔥 SÓLO LLAMAMOS AL VIEWMODEL
                onToggleFavorite = homeViewModel::toggleFavorite,
                onDeleteClass = homeViewModel::deleteClass,
                classRepository = classRepository,
                profileRepository = profileRepository,

            )
        }

        // 3. Initial Setup Screen (Nueva pantalla para username/styles)
        composable("initial_setup") {
            // 🔥 CAMBIO CLAVE: Pasar el authRepository a InitialSetupScreen
            InitialSetupScreen (
                authRepository = authRepository, // <-- AGREGAR ESTO
                onSetupComplete = {
                    // Navega a 'home' después de completar el setup
                    navController.navigate("home") { popUpTo("initial_setup") { inclusive = true } }
                }
            )
        }

        // 8. Public Profile Screen
        composable(
            route = "public_profile/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")

            if (userId.isNullOrEmpty()) {
                Toast.makeText(context, "Error: ID de usuario no proporcionado.", Toast.LENGTH_SHORT).show()
                navController.popBackStack()
            } else {
                Log.d("NavCheck", "Navegando a PublicProfile con ID: $userId")
                PublicProfileScreen(
                    userId = userId,
                    apiService = apiService,
                    // 🔥 PASANDO TODOS LOS REPOSITORIOS Y CALLBACKS REQUERIDOS
                    navController = navController,
                    classRepository = classRepository,
                    profileRepository = profileRepository,
                    favoriteClassIds = favoriteClassIds,
                    onToggleFavorite = homeViewModel::toggleFavorite,
                    onPublisherClick = { publisherId ->
                        // Lógica de navegación: si es el perfil propio, navegar a "profile", sino a "public_profile"
                        if (user?.id == publisherId) {
                            navController.navigate("profile")
                        } else {
                            navController.navigate("public_profile/$publisherId")
                        }
                    },
                    onDeleteClass = homeViewModel::deleteClass
                )
            }
        }

        // 🔥 NUEVA RUTA DE BÚSQUEDA DE USUARIOS
        composable(route = "user_search_route") { backStackEntry ->
            // 🚨 Obtén tu UserSearchViewModel aquí.
            // Necesitas el factory que definimos para inyectar el repositorio.
            val userSearchViewModel: UserSearchViewModel = viewModel(factory = UserSearchViewModelFactory)

            UserSearchScreen(
                viewModel = userSearchViewModel,
                onBackClick = {
                    navController.popBackStack() // Para volver a la pantalla anterior (HomeScreen)
                },
                // Al seleccionar un usuario, navegamos a su perfil público o al propio.
                onUserSelected = { userId ->
                    // Asumimos que la ruta de perfil público es "public_profile/{id}"
                    navController.navigate("public_profile/$userId")
                }
            )
        }

        composable("edit_profile") {
            EditProfileScreen(
                navController = navController,
                viewModel = profileViewModel
            )
        }

    }
}