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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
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
import com.example.danceconnectapp.ui.screens.HomeScreen
import com.example.danceconnectapp.ui.screens.ProfileScreen
import com.example.danceconnectapp.ui.screens.AddClassScreen
import com.example.danceconnectapp.ui.screens.LoginScreen
import com.example.danceconnectapp.ui.screens.SplashScreen
import com.example.danceconnectapp.ui.screens.DanceClass
import com.example.danceconnectapp.ui.screens.PlaylistScreen
import com.example.danceconnectapp.ui.screens.Post
import com.example.danceconnectapp.ui.screens.UserProfile
import com.example.danceconnectapp.viewmodel.LoginViewModel
import com.example.danceconnectapp.viewmodel.PlaylistViewModel
import com.example.danceconnectapp.viewmodel.ProfileViewModel
import com.example.danceconnectapp.viewmodel.factory.LoginViewModelFactory
import com.example.danceconnectapp.viewmodel.factory.PlaylistViewModelFactory
import com.example.danceconnectapp.viewmodel.factory.ProfileViewModelFactory
import java.sql.Date
import java.util.Calendar
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
    prefs: UserPrefs, // <--- AGREGAR ESTO
    scope: CoroutineScope,
    navController: NavController,
    context: Context
    // Opcional: Agrega un Toast, Context, o un ViewModel para guardar el token
) {
    if (idToken == null) {
        Log.e("AuthFlow", "Token ID nulo después de un login exitoso. Fallo la secuencia.")
        return
    }

    // Usamos el scope para ejecutar la llamada de red de forma asíncrona
    scope.launch {
            try {
                val requestBody = GoogleLoginRequest(idToken = idToken)
                val response = apiService.loginWithGoogle(requestBody)

                if (response.isSuccessful) {
                    val loginResponse = response.body()

                    // 🔥 AQUÍ ESTÁ EL ERROR. CORRIGE ESTO:

                    // ❌ INCORRECTO (Lo que probablemente tienes):
                    // prefs.saveAuthToken(idToken)

                    // ✅ CORRECTO (Guardar el token que crea FLASK):
                    val backendToken = loginResponse?.accessToken
                    if (!backendToken.isNullOrEmpty()) {
                        prefs.saveAuthToken(backendToken) // <--- Guardamos el token del servidor

                        // Opcional: Guardar el ID propio de tu base de datos si viene en la respuesta
                        // loginResponse.user.id?.let { prefs.saveUserId(it) }

                        Log.d("AuthFlow", "Login exitoso. Token de Backend guardado.")
                        navController.navigate("home") { popUpTo("login") { inclusive = true } }
                    }
                } else {
                    Log.e("AuthFlow", "Error en login backend: ${response.code()}")
                }

        } catch (e: Exception) {
            // 5. Fallo de Red (No se pudo conectar al 192.168.100.23:5000)
            Log.e("AuthFlow", "Fallo de conexión de red", e)
            Log.e("AUTH", "Error de red/parsing: ${e.message}", e) // Añadir 'e' para stack trace
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show() // Muestra el mensaje real
            // Esto ocurriría si tu BASE_URL fuera incorrecta o si el servidor Flask se cayera.
            // MUESTRA EL TOAST DE ERROR DE RED
            Toast.makeText(context, "Error de red: ¿Está Flask corriendo en la IP correcta?", Toast.LENGTH_LONG).show()}
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val classes = remember { mutableStateListOf<DanceClass>() }

    val scope = rememberCoroutineScope ()

    // --- SETUP DE DEPENDENCIAS (Repositories y Factories) ---
    // 1. UserPrefs (Necesario para Repositorios)
    val prefs = remember { UserPrefs(context) }

    // ==========================================================
    // ✅ CORRECCIÓN CRUCIAL: Inicializar Retrofit de forma temprana
    // Usamos remember(context) para asegurar que se ejecute una sola vez
    // ANTES de que se creen los Repositorios.
    // ==========================================================
    // 2. OBTENER LA INSTANCIA DEL API SERVICE
    // Asumimos que RetrofitClient.getApi(context) retorna la instancia de ApiService
    val apiService: ApiService = remember(context) {
        RetrofitClient.getApi(context)
    }
    // 2. Repositories (Ahora es seguro crearlos)
    val authRepository = remember { AuthRepository(prefs) }
    val playlistRepository = remember { PlaylistRepository(prefs) }
    val profileRepository = remember { ProfileRepository(prefs) } // 🔥 NUEVO REPOSITORIO

    // 3. Factories
    val loginFactory = remember { LoginViewModelFactory(authRepository) }
    val playlistFactory = remember { PlaylistViewModelFactory(playlistRepository) }
    val profileFactory = remember { ProfileViewModelFactory(profileRepository) } // 🔥 NUEVA FACTORY

    // 4. Configuración de Google Sign-In (GSO)
    val gso = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("218260974204-gbpikgf59e0se9a7v606cukt0qj8sq28.apps.googleusercontent.com") // CRUCIAL para autenticar con el backend/Firebase
            .requestEmail()
            .build()
    }

    // Cliente de Google Sign-In
    val googleSignInClient = remember { GoogleSignIn.getClient(context, gso) }

    // --- FUNCION PARA ABRIR SPOTIFY CON UN INTENT ---
    val launchSpotify: (String) -> Unit = { playlistUri ->
        try {
            // Un URI de Spotify se ve como: "spotify:playlist:37i9dQZF1DXcBWIGoYBM5M"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(playlistUri))
            context.startActivity(intent)
        } catch (e: Exception) {
            // Manejar el caso donde Spotify no está instalado o hay un error
            Log.e("SpotifyOpen", "Error al intentar abrir Spotify con URI: $playlistUri", e)
            // Opcional: Fallback a un navegador web si el intent falla
            try {
                // Reemplazamos "spotify:" por la URL web de Spotify (asumiendo que el URI es del formato estándar)
                val webUri = playlistUri.replace("spotify:", "https://open.spotify.com/")
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(webUri))
                context.startActivity(webIntent)
            } catch (webE: Exception) {
                Log.e("SpotifyOpen", "Fallo el fallback web: $webE")
                // Aquí podrías mostrar un Toast al usuario
            }
        }
    }

    // Helper simple para crear una fecha futura para los ejemplos
    fun getFutureSqlDate(days: Int): Date {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, days)
        // java.util.Date a java.sql.Date (ambos usan el timestamp long)
        return Date(calendar.timeInMillis)
    }

    // Cargar datos iniciales
    LaunchedEffect(Unit) {
        // Mantenemos la carga de datos aquí, ya que es una operación de efecto secundario (side-effect)
        classes.addAll(
            listOf(
                DanceClass("dd1t5","Salsa Rápida", "Salsa", "Principiante", "2025-11-23","https://scontent.fagu4-1.fna.fbcdn.net/v/t51.75761-15/509262420_18377430604192103_1243670006643027085_n.jpg?_nc_cat=105&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGZY5fC_c0lA-eCPh_WNlwdO-ZZqD5yRSA75lmoPnJFIAbOirGDG9uu3zNEpZnS6FRHlmdtYmT2NytBFjZgajqY&_nc_ohc=Q5nDtPkBwscQ7kNvwGV4i4G&_nc_oc=AdnmzmfKtQEfDvkZGKKrg5ynyPVkqXT3DiaKpKdzmiH3eqwJFZq0KAmoiMpM5F8ojV7y8fDqhTZLtKNzj4PVngZO&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=fziCDB16yXUM_0bXI8WYWQ&oh=00_Afi1WvQS2ti97gVZBEznzbaTfH1mu613Dy9zPGFBEYPYvw&oe=69242380"),
                DanceClass("ddt25","Ballet Clásico", "Ballet", "Avanzado","2025-11-23", "https://scontent.fagu4-1.fna.fbcdn.net/v/t51.75761-15/504000700_18377514673192103_2582446249923804434_n.jpg?_nc_cat=104&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGj6nThIGyqFD5U_Sw_dzJnTuv2n30Icd1O6_affQhx3UK0xjULBT624DnZz5qFMIekQx4i-h1zzNJizAdeCjCY&_nc_ohc=wjjN4Friyz4Q7kNvwFr2Glc&_nc_oc=AdlGaU6GKWasrkCH_GFFiqwjKFf36HipX7wOv7s0DuOL5lyXnXksDF96pMKrVHvFFsHzhHlLfQgon_P_rhvrgvxH&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=OVfrEq9RgF56eWwFryQKhg&oh=00_AfjRKMAPBc11kqhz7HeyZb_MdWJCDG3AnWYvXN8NUd3jfg&oe=6924256F"),
                DanceClass("ddt53","Jazz Fusion", "Jazz", "Intermedio","2025-11-23", "https://scontent.fagu4-1.fna.fbcdn.net/v/t51.82787-15/572663282_18396593005192103_7230898758269683360_n.jpg?_nc_cat=111&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeHn3NwEQLm8E1klE3yjZYCrKpAb1fWGx9cqkBvV9YbH17WN17kTLIIGs8uPcOVioyWCEuIBAReUKYGNpzEHmUVi&_nc_ohc=q5Iot4nv2Z8Q7kNvwHtX8aQ&_nc_oc=AdkNVqIN5PX8U-lfXOm7VSOtuZdyk481ph8AXZG58MGAqrcLgUWyT1qdyK1KBE74oMDeaJkn-_Jbls6pFgegd77I&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=MydjM5b_lNlCkgWR2zt6qg&oh=00_AfjW_BcAFfip56w3VjJcC6Ao7JWK_gyhICvsos4j66pAJQ&oe=6924205F"),
                DanceClass("ddt5","RECLUTAMIENTO", "Casting", "","2025-11-23", "https://scontent.fagu3-1.fna.fbcdn.net/v/t51.82787-15/571037975_18539290948059759_3019500081084335192_n.jpg?_nc_cat=104&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeFK472g0B-5g340wZpoNkDUftUHmTxgAxF-1QeZPGADEV_uLskuyZbx1dKC_CD2_4djC_UyC-Xid5BF_NkLKQTn&_nc_ohc=PAyohr_o9WYQ7kNvwGRcxYC&_nc_oc=AdlYoYvpkiUHfES_6jeM-qFWE07LNhT5_Q9RUMemtQnJNei0Fi8GFmSlrjpa2WoSStcbDDdj0NnBDcItzjyCeVot&_nc_zt=23&_nc_ht=scontent.fagu3-1.fna&_nc_gid=ACOAK6sn30OpAP3OnCqGWA&oh=00_AfiAQrRPE_Pj54xrKgQIuZ8PaJVGrgFLHOJuzZnn1Lp_9g&oe=6926B2CE"),
                DanceClass("3ddt5","ShowCase ReSound", "Showcase", "FREE", "2025-11-23","https://scontent.fagu4-1.fna.fbcdn.net/v/t39.30808-6/469193012_18353230372192103_4701725994456148910_n.jpg?_nc_cat=110&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGpk9gVSF5DdkCX0dHLMN2BCWo9cnbWEWEJaj1ydtYRYbE6EvUpiV8QJIjnuUEkNKlL1--L5vDhzRM-23yczRre&_nc_ohc=WD1XqRRcuFMQ7kNvwGsHqAc&_nc_oc=AdnEvkhVLMki0JNNbv903QOiCwxxUGXS5Kay82D3Tp_HuzcWspgddWKqLeGXslCYfv07G7WazLPHrdwNlqxJMxPT&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=cX0GMapNypbqUeV18ZrchA&oh=00_AfhHCPkGoujSikSxsu2JqlQcwTHBiBRFmP121zJFaJ3sLw&oe=69241E3C"),
                DanceClass("dd4t5","MBM Avanzado", "Hip-Hop", "Avanzado", "2025-11-23","https://scontent.fagu3-1.fna.fbcdn.net/v/t51.75761-15/465492283_18348934210192103_8638700925748983349_n.jpg?_nc_cat=110&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGiE5tvWAeaF3ZklF8l-0Y4Lxhzi6C2DH4vGHOLoLYMfhWrzrXi-U31dq_g0rPRzPLZqXyvDXmUKSfP1v4dMNBF&_nc_ohc=W1jxo28-qKAQ7kNvwFzqVW7&_nc_oc=AdmZiZepM0enMhxbVcHm9bOgg4DHaJDPzQaonO0QAuSMzT4EBgqPgMzMNvNF9oEJ6EGHgd561WTyklf2zJrWwSU6&_nc_zt=23&_nc_ht=scontent.fagu3-1.fna&_nc_gid=9DceQ0GAiUIL0Elkq_PaZg&oh=00_AfgR9WBmIJ2w2EXjXGhj3WJGdSMzD1BX1eyhnlCuy-Ydcw&oe=6926CB60"),
                DanceClass("dd5t5","Salsa Rápida", "Salsa", "Principiante","2025-11-23", "https://scontent.fagu4-1.fna.fbcdn.net/v/t51.75761-15/509262420_18377430604192103_1243670006643027085_n.jpg?_nc_cat=105&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGZY5fC_c0lA-eCPh_WNlwdO-ZZqD5yRSA75lmoPnJFIAbOirGDG9uu3zNEpZnS6FRHlmdtYmT2NytBFjZgajqY&_nc_ohc=Q5nDtPkBwscQ7kNvwGV4i4G&_nc_oc=AdnmzmfKtQEfDvkZGKKrg5ynyPVkqXT3DiaKpKdzmiH3eqwJFZq0KAmoiMpM5F8ojV7y8fDqhTZLtKNzj4PVngZO&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=fziCDB16yXUM_0bXI8WYWQ&oh=00_Afi1WvQS2ti97gVZBEznzbaTfH1mu613Dy9zPGFBEYPYvw&oe=69242380"),
                DanceClass("ddt65","ShowCase ReSound", "Showcase", "FREE","2025-11-23", "https://scontent.fagu4-1.fna.fbcdn.net/v/t39.30808-6/469193012_18353230372192103_4701725994456148910_n.jpg?_nc_cat=110&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGpk9gVSF5DdkCX0dHLMN2BCWo9cnbWEWEJaj1ydtYRYbE6EvUpiV8QJIjnuUEkNKlL1--L5vDhzRM-23yczRre&_nc_ohc=WD1XqRRcuFMQ7kNvwGsHqAc&_nc_oc=AdnEvkhVLMki0JNNbv903QOiCwxxUGXS5Kay82D3Tp_HuzcWspgddWKqLeGXslCYfv07G7WazLPHrdwNlqxJMxPT&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=cX0GMapNypbqUeV18ZrchA&oh=00_AfhHCPkGoujSikSxsu2JqlQcwTHBiBRFmP121zJFaJ3sLw&oe=69241E3C"),
                DanceClass("ddt75","Jazz Fusion", "Jazz", "Intermedio", "2025-11-23","https://scontent.fagu3-1.fna.fbcdn.net/v/t39.30808-6/482053036_1057057443120329_1871657617903086873_n.jpg?_nc_cat=106&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeF05FSl56fiPYfHMuiDJz7KSq3TzcSw3xVKrdPNxLDfFVIR-xUkli95rQg3Nf0t-Q7zNlXXBf2JsH0BYXHl9Yat&_nc_ohc=6p4lGQ73ggYQ7kNvwFxUgR5&_nc_oc=AdmR-j8WsP7bMId0jIKnjRh-uNGPEYmRKd1uoovOMZ8SYk-zgQQypAQKFLJwKoZ5wu-LkeYpupadQZXWEAr-va55&_nc_zt=23&_nc_ht=scontent.fagu3-1.fna&_nc_gid=hRNilZBYhNQD2ggC0sYGhw&oh=00_AfjBr_bYP3GPBShxYnyq7HE_Pa2ydrue-PPFgSEVI2yK8w&oe=69269EE9"),
                DanceClass("ddt55","ShowCase ReSound", "Showcase", "FREE", "2025-11-23","https://scontent.fagu4-1.fna.fbcdn.net/v/t39.30808-6/469193012_18353230372192103_4701725994456148910_n.jpg?_nc_cat=110&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGpk9gVSF5DdkCX0dHLMN2BCWo9cnbWEWEJaj1ydtYRYbE6EvUpiV8QJIjnuUEkNKlL1--L5vDhzRM-23yczRre&_nc_ohc=WD1XqRRcuFMQ7kNvwGsHqAc&_nc_oc=AdnEvkhVLMki0JNNbv903QOiCwxxUGXS5Kay82D3Tp_HuzcWspgddWKqLeGXslCYfv07G7WazLPHrdwNlqxJMxPT&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=cX0GMapNypbqUeV18ZrchA&oh=00_AfhHCPkGoujSikSxsu2JqlQcwTHBiBRFmP121zJFaJ3sLw&oe=69241E3C"),
                DanceClass("d1dt5","Ballet Clásico", "Ballet", "Avanzado", "2025-11-23","https://scontent.fagu4-1.fna.fbcdn.net/v/t51.75761-15/504000700_18377514673192103_2582446249923804434_n.jpg?_nc_cat=104&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGj6nThIGyqFD5U_Sw_dzJnTuv2n30Icd1O6_affQhx3UK0xjULBT624DnZz5qFMIekQx4i-h1zzNJizAdeCjCY&_nc_ohc=wjjN4Friyz4Q7kNvwFr2Glc&_nc_oc=AdlGaU6GKWasrkCH_GFFiqwjKFf36HipX7wOv7s0DuOL5lyXnXksDF96pMKrVHvFFsHzhHlLfQgon_P_rhvrgvxH&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=OVfrEq9RgF56eWwFryQKhg&oh=00_AfjRKMAPBc11kqhz7HeyZb_MdWJCDG3AnWYvXN8NUd3jfg&oe=6924256F"),
                )
        )
    }

    NavHost(navController = navController, startDestination = "splash") {

        // 1. Splash Screen
        composable("splash") {
            SplashScreen(
                onTimeout = { isLoggedIn ->
                    if (isLoggedIn) {
                        navController.navigate("home") {
                            popUpTo("splash") { inclusive = true }
                        }
                    } else {
                        navController.navigate("login") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                }
            )
        }

        // 2. Login Screen
        // --- PANTALLA DE LOGIN CORREGIDA ---
        composable("login") {
            val loginViewModel: LoginViewModel = viewModel(factory = loginFactory)

            // 1. Creamos el Launcher AQUÍ DENTRO para tener acceso al ViewModel y NavController
            val googleSignInLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) { result ->
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                try {
                    val account = task.getResult(ApiException::class.java)
                    val idToken = account?.idToken

                    if (idToken != null) {
                        Log.d("GoogleAuth", "Token obtenido: $idToken")
                        // 🔥 PASAR 'prefs' AQUÍ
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

            // 3. Observamos errores del ViewModel para mostrarlos en pantalla
            LaunchedEffect(loginViewModel.error) {
                loginViewModel.error?.let {
                    Toast.makeText(context, "Error de servidor: $it", Toast.LENGTH_LONG).show()
                }
            }

            LoginScreen(
                onGoogleSignIn = {
                    // Lanzamos el intent de Google
                    val signInIntent = googleSignInClient.signInIntent
                    googleSignInLauncher.launch(signInIntent)
                },
                onGuestSignIn = {
                    navController.navigate("home") { popUpTo("login") { inclusive = true } }
                }
            )
        }

        // 3. Home Screen (Sin transiciones especiales, usa la predeterminada o fade)
        composable("home") {
            HomeScreen(
                classes = classes,
                onNotificationClick = { },
                onAddClassClick = { navController.navigate("add_class") },
                onProfileClick = { navController.navigate("profile") },
                onPlaylistClick = { navController.navigate("playlists") },
                onSaveNewClass = { newClass -> classes.add(newClass) }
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

            // Usa la asignación directa ('=')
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

        // 5. Profile (ANIMADO: Efecto espejo / Modal desde abajo)
        // 5. Profile (AHORA: Deslizamiento horizontal estándar)
        composable(
            route = "profile",
            // ➡️ ENTRADA: La pantalla entra desde la DERECHA hacia la izquierda
            enterTransition = {
                slideInHorizontally (
                    initialOffsetX = { fullWidth -> fullWidth }, // Empieza totalmente a la derecha
                    animationSpec = tween(500)
                ) + fadeIn(tween(500))
            },
            // ⬅️ SALIDA (Botón atrás): La pantalla se desliza hacia la DERECHA para salir
            popExitTransition = {
                slideOutHorizontally (
                    targetOffsetX = { fullWidth -> fullWidth }, // Termina totalmente a la derecha
                    animationSpec = tween(500)
                ) + fadeOut(tween(500))
            },
            // (Opcional) Si desde perfil navegas a otra pantalla más profunda (ej. Editar Perfil):
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> -fullWidth }, // Se va hacia la izquierda
                    animationSpec = tween(500)
                ) + fadeOut(tween(500))
            },
            // (Opcional) Si vuelves a Perfil desde una pantalla más profunda:
            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> -fullWidth }, // Vuelve desde la izquierda
                    animationSpec = tween(500)
                ) + fadeIn(tween(500))
            }
        ) {
            // 🔥 INYECCIÓN DEL VIEWMODEL 🔥
            val profileViewModel: ProfileViewModel = viewModel(factory = profileFactory)

            ProfileScreen(
                viewModel = profileViewModel,
                onEditProfileClick = { /* TODO: Navegar a pantalla de edición */ },
                // 🔥 NUEVO: Callback de Logout
                onLogoutSuccess = {
                    // Redirigir a Login y limpiar la pila de navegación
                    navController.navigate("login") {
                        // Evita que el usuario pueda volver a Home/Profile con el botón atrás
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }

        // 6. Add Class (Animación estándar de nueva pantalla)
        composable(
            route = "add_class",
            // Entra desde la DERECHA
            enterTransition = { slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(400)) },
            // Sale hacia la DERECHA (al dar atrás)
            popExitTransition = { slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(400)) }
        ) {
            // Aquí llamaremos al nuevo componente, pasando el controlador para la navegación final
            AddClassScreen(
                onClassCreated = { newClass ->
                    // 1. Guardar la clase (usando el NavController para acceder a la lógica del padre)
                    // NOTA: Para guardar la clase en la lista 'classes', necesitarás pasar 'onSaveNewClass'
                    // a través del NavHost. Por simplicidad, navegaremos de vuelta a home.
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true } // Volver a home y limpiar el stack
                    }
                },
                onDismiss = {
                    navController.popBackStack() // Cerrar la pantalla si el usuario cancela o pulsa atrás
                }
            )
        }
    }
}