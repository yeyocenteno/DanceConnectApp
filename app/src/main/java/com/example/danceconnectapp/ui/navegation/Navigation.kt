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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import com.example.danceconnectapp.data.model.GoogleLoginRequest
import com.example.danceconnectapp.data.remote.ApiService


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
    // 🔥 INSTANCIA DEL REPOSITORIO DE CLASES
    val classRepository = remember { ClassRepository(prefs) }

    // 3. Factories
    val loginFactory = remember { LoginViewModelFactory(authRepository) }
    val playlistFactory = remember { PlaylistViewModelFactory(playlistRepository) }
    val profileFactory = remember { ProfileViewModelFactory(profileRepository) }
    // 🔥 INSTANCIA DE LA FACTORY DE HOME
    val homeFactory = remember { HomeViewModelFactory(classRepository) }

    // 4. Configuración de Google Sign-In (GSO)
    val gso = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("218260974204-gbpikgf59e0se9a7v606cukt0qj8sq28.apps.googleusercontent.com")
            .requestEmail()
            .build()
    }

    val googleSignInClient = remember { GoogleSignIn.getClient(context, gso) }

    // --- FUNCION PARA ABRIR SPOTIFY CON UN INTENT ---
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
                        handleGoogleSignInSuccess(idToken, apiService, prefs, scope, navController, context)
                    } else {
                        Log.e("GoogleAuth", "El token es nulo")
                        Toast.makeText(context, "Error obteniendo credenciales", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: ApiException) {
                    Log.w("GoogleAuth", "Fallo sign-in: ${e.statusCode}", e)
                    Toast.makeText(context, "Cancelado o Error de Google", Toast.LENGTH_SHORT).show()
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
            // 🔥 INSTANCIA DEL VIEWMODEL DE HOME
            val homeViewModel: HomeViewModel = viewModel(factory = homeFactory)

            // 🔥 OBTENEMOS LA LISTA REAL DEL VIEWMODEL
            val classes = homeViewModel.classes
            val isLoading by homeViewModel.isLoading
            val error by homeViewModel.error

            // Cargamos las clases si el VM se acaba de inicializar o si se necesita recargar
            LaunchedEffect(Unit) {
                if (classes.isEmpty()) {
                    homeViewModel.loadClasses()
                }
            }

            // Si hay un error al cargar, lo mostramos
            if (error != null) {
                Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            }


            HomeScreen(
                classes = classes, // ✅ Lista real
                // 🔥 CORRECCIÓN: Usar 'isLoading' con 'is' (mismo nombre que en HomeScreen.kt)
                isLoading = isLoading,
                onNotificationClick = { },
                onAddClassClick = { navController.navigate("add_class") },
                onProfileClick = { navController.navigate("profile") },
                onPlaylistClick = { navController.navigate("playlists") },
                // ❌ CORRECCIÓN: ELIMINAR ESTE PARÁMETRO
                // onSaveNewClass = { /* Ya no usado, la acción de guardar va en AddClassScreen */ }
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
                onPlaylistClicked = launchSpotify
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
                onEditProfileClick = { /* TODO: Navegar a pantalla de edición */ },
                onLogoutSuccess = {
                    navController.navigate("login") { popUpTo("home") { inclusive = true } }
                },
                onNavigateToFavorites = {

                }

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
            val homeViewModel: HomeViewModel = viewModel(factory = homeFactory)

            AddClassScreen(
                // ✅ CUANDO LA CLASE ES CREADA Y VALIDADA EN EL FORMULARIO
                onClassCreated = { newClass ->
                    homeViewModel.createClass(newClass) {
                        // 1. Mostrar Toast de éxito
                        Toast.makeText(context, "Clase publicada con éxito!", Toast.LENGTH_SHORT).show()
                        // 2. Volver a la pantalla principal
                        navController.popBackStack()
                    }
                },
                onDismiss = {
                    navController.popBackStack()
                }
            )
        }

    }
}