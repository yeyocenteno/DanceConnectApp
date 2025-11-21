package com.example.danceconnectapp.ui.navegation

import android.content.Context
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.danceconnectapp.ui.screens.HomeScreen
import com.example.danceconnectapp.ui.screens.ProfileScreen
import com.example.danceconnectapp.ui.screens.AddClassScreen
import com.example.danceconnectapp.ui.screens.LoginScreen
import com.example.danceconnectapp.ui.screens.SplashScreen
import com.example.danceconnectapp.ui.screens.DanceClass
import com.example.danceconnectapp.ui.screens.Post
import com.example.danceconnectapp.ui.screens.UserProfile
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.repository.AuthRepository
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.data.repository.PlaylistRepository
import com.example.danceconnectapp.data.repository.ProfileRepository
import com.example.danceconnectapp.viewmodel.HomeViewModel
import com.example.danceconnectapp.viewmodel.PlaylistViewModel
import com.example.danceconnectapp.viewmodel.ProfileViewModel
import com.example.danceconnectapp.viewmodel.factory.HomeViewModelFactory
import com.example.danceconnectapp.viewmodel.factory.ProfileViewModelFactory


// Datos de prueba
private val dummyProfile = UserProfile(
    username = "Usuario_Prueba",
    bio = "Perfil de prueba para navegación.",
    profileImageUrl = "https://picsum.photos/id/64/200/200",
    followerCount = 100,
    followingCount = 50,
    postCount = 10,
    favoriteStyles = listOf("Salsa", "Jazz"),
    posts = listOf(Post(1, "https://picsum.photos/300/300"))
)

@Composable
fun AppNavigation(context: Context = androidx.compose.ui.platform.LocalContext.current) {
    val navController = rememberNavController()

    val classes = remember { mutableStateListOf<DanceClass>() }

    val homeViewModel: HomeViewModel = viewModel()
    val profileViewModel: ProfileViewModel = viewModel()
    val playlistViewModel: PlaylistViewModel = viewModel()
    val prefs = remember { UserPrefs(context) }

    val authRepository = remember { AuthRepository(prefs) }
    val classRepository = remember { ClassRepository(prefs) }
    val playlistRepository = remember { PlaylistRepository(prefs) }
    val profileRepository = remember { ProfileRepository(prefs) }

    // Cargar datos iniciales
    LaunchedEffect(Unit) {
        classes.addAll(
            listOf(
                DanceClass("Salsa Rápida", "Salsa", "Principiante", "https://scontent.fagu4-1.fna.fbcdn.net/v/t51.75761-15/509262420_18377430604192103_1243670006643027085_n.jpg?_nc_cat=105&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGZY5fC_c0lA-eCPh_WNlwdO-ZZqD5yRSA75lmoPnJFIAbOirGDG9uu3zNEpZnS6FRHlmdtYmT2NytBFjZgajqY&_nc_ohc=Q5nDtPkBwscQ7kNvwGV4i4G&_nc_oc=AdnmzmfKtQEfDvkZGKKrg5ynyPVkqXT3DiaKpKdzmiH3eqwJFZq0KAmoiMpM5F8ojV7y8fDqhTZLtKNzj4PVngZO&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=fziCDB16yXUM_0bXI8WYWQ&oh=00_Afi1WvQS2ti97gVZBEznzbaTfH1mu613Dy9zPGFBEYPYvw&oe=69242380"),
                DanceClass("ShowCase ReSound", "Showcase", "FREE", "https://scontent.fagu4-1.fna.fbcdn.net/v/t39.30808-6/469193012_18353230372192103_4701725994456148910_n.jpg?_nc_cat=110&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGpk9gVSF5DdkCX0dHLMN2BCWo9cnbWEWEJaj1ydtYRYbE6EvUpiV8QJIjnuUEkNKlL1--L5vDhzRM-23yczRre&_nc_ohc=WD1XqRRcuFMQ7kNvwGsHqAc&_nc_oc=AdnEvkhVLMki0JNNbv903QOiCwxxUGXS5Kay82D3Tp_HuzcWspgddWKqLeGXslCYfv07G7WazLPHrdwNlqxJMxPT&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=cX0GMapNypbqUeV18ZrchA&oh=00_AfhHCPkGoujSikSxsu2JqlQcwTHBiBRFmP121zJFaJ3sLw&oe=69241E3C"),
                DanceClass("Ballet Clásico", "Ballet", "Avanzado", "https://scontent.fagu4-1.fna.fbcdn.net/v/t51.75761-15/504000700_18377514673192103_2582446249923804434_n.jpg?_nc_cat=104&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGj6nThIGyqFD5U_Sw_dzJnTuv2n30Icd1O6_affQhx3UK0xjULBT624DnZz5qFMIekQx4i-h1zzNJizAdeCjCY&_nc_ohc=wjjN4Friyz4Q7kNvwFr2Glc&_nc_oc=AdlGaU6GKWasrkCH_GFFiqwjKFf36HipX7wOv7s0DuOL5lyXnXksDF96pMKrVHvFFsHzhHlLfQgon_P_rhvrgvxH&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=OVfrEq9RgF56eWwFryQKhg&oh=00_AfjRKMAPBc11kqhz7HeyZb_MdWJCDG3AnWYvXN8NUd3jfg&oe=6924256F"),
                DanceClass("Jazz Fusion", "Jazz", "Intermedio", "https://scontent.fagu4-1.fna.fbcdn.net/v/t51.82787-15/572663282_18396593005192103_7230898758269683360_n.jpg?_nc_cat=111&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeHn3NwEQLm8E1klE3yjZYCrKpAb1fWGx9cqkBvV9YbH17WN17kTLIIGs8uPcOVioyWCEuIBAReUKYGNpzEHmUVi&_nc_ohc=q5Iot4nv2Z8Q7kNvwHtX8aQ&_nc_oc=AdkNVqIN5PX8U-lfXOm7VSOtuZdyk481ph8AXZG58MGAqrcLgUWyT1qdyK1KBE74oMDeaJkn-_Jbls6pFgegd77I&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=MydjM5b_lNlCkgWR2zt6qg&oh=00_AfjW_BcAFfip56w3VjJcC6Ao7JWK_gyhICvsos4j66pAJQ&oe=6924205F"),
                DanceClass("ShowCase ReSound", "Showcase", "FREE", "https://scontent.fagu4-1.fna.fbcdn.net/v/t39.30808-6/469193012_18353230372192103_4701725994456148910_n.jpg?_nc_cat=110&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGpk9gVSF5DdkCX0dHLMN2BCWo9cnbWEWEJaj1ydtYRYbE6EvUpiV8QJIjnuUEkNKlL1--L5vDhzRM-23yczRre&_nc_ohc=WD1XqRRcuFMQ7kNvwGsHqAc&_nc_oc=AdnEvkhVLMki0JNNbv903QOiCwxxUGXS5Kay82D3Tp_HuzcWspgddWKqLeGXslCYfv07G7WazLPHrdwNlqxJMxPT&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=cX0GMapNypbqUeV18ZrchA&oh=00_AfhHCPkGoujSikSxsu2JqlQcwTHBiBRFmP121zJFaJ3sLw&oe=69241E3C"),
                DanceClass("Ballet Clásico", "Ballet", "Avanzado", "https://scontent.fagu4-1.fna.fbcdn.net/v/t51.75761-15/504000700_18377514673192103_2582446249923804434_n.jpg?_nc_cat=104&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGj6nThIGyqFD5U_Sw_dzJnTuv2n30Icd1O6_affQhx3UK0xjULBT624DnZz5qFMIekQx4i-h1zzNJizAdeCjCY&_nc_ohc=wjjN4Friyz4Q7kNvwFr2Glc&_nc_oc=AdlGaU6GKWasrkCH_GFFiqwjKFf36HipX7wOv7s0DuOL5lyXnXksDF96pMKrVHvFFsHzhHlLfQgon_P_rhvrgvxH&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=OVfrEq9RgF56eWwFryQKhg&oh=00_AfjRKMAPBc11kqhz7HeyZb_MdWJCDG3AnWYvXN8NUd3jfg&oe=6924256F"),
                DanceClass("Salsa Rápida", "Salsa", "Principiante", "https://scontent.fagu4-1.fna.fbcdn.net/v/t51.75761-15/509262420_18377430604192103_1243670006643027085_n.jpg?_nc_cat=105&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGZY5fC_c0lA-eCPh_WNlwdO-ZZqD5yRSA75lmoPnJFIAbOirGDG9uu3zNEpZnS6FRHlmdtYmT2NytBFjZgajqY&_nc_ohc=Q5nDtPkBwscQ7kNvwGV4i4G&_nc_oc=AdnmzmfKtQEfDvkZGKKrg5ynyPVkqXT3DiaKpKdzmiH3eqwJFZq0KAmoiMpM5F8ojV7y8fDqhTZLtKNzj4PVngZO&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=fziCDB16yXUM_0bXI8WYWQ&oh=00_Afi1WvQS2ti97gVZBEznzbaTfH1mu613Dy9zPGFBEYPYvw&oe=69242380"),
                DanceClass("ShowCase ReSound", "Showcase", "FREE", "https://scontent.fagu4-1.fna.fbcdn.net/v/t39.30808-6/469193012_18353230372192103_4701725994456148910_n.jpg?_nc_cat=110&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGpk9gVSF5DdkCX0dHLMN2BCWo9cnbWEWEJaj1ydtYRYbE6EvUpiV8QJIjnuUEkNKlL1--L5vDhzRM-23yczRre&_nc_ohc=WD1XqRRcuFMQ7kNvwGsHqAc&_nc_oc=AdnEvkhVLMki0JNNbv903QOiCwxxUGXS5Kay82D3Tp_HuzcWspgddWKqLeGXslCYfv07G7WazLPHrdwNlqxJMxPT&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=cX0GMapNypbqUeV18ZrchA&oh=00_AfhHCPkGoujSikSxsu2JqlQcwTHBiBRFmP121zJFaJ3sLw&oe=69241E3C"),
                DanceClass("Ballet Clásico", "Ballet", "Avanzado", "https://scontent.fagu4-1.fna.fbcdn.net/v/t51.75761-15/504000700_18377514673192103_2582446249923804434_n.jpg?_nc_cat=104&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGj6nThIGyqFD5U_Sw_dzJnTuv2n30Icd1O6_affQhx3UK0xjULBT624DnZz5qFMIekQx4i-h1zzNJizAdeCjCY&_nc_ohc=wjjN4Friyz4Q7kNvwFr2Glc&_nc_oc=AdlGaU6GKWasrkCH_GFFiqwjKFf36HipX7wOv7s0DuOL5lyXnXksDF96pMKrVHvFFsHzhHlLfQgon_P_rhvrgvxH&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=OVfrEq9RgF56eWwFryQKhg&oh=00_AfjRKMAPBc11kqhz7HeyZb_MdWJCDG3AnWYvXN8NUd3jfg&oe=6924256F"),
                DanceClass("Jazz Fusion", "Jazz", "Intermedio", "https://scontent.fagu4-1.fna.fbcdn.net/v/t51.82787-15/572663282_18396593005192103_7230898758269683360_n.jpg?_nc_cat=111&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeHn3NwEQLm8E1klE3yjZYCrKpAb1fWGx9cqkBvV9YbH17WN17kTLIIGs8uPcOVioyWCEuIBAReUKYGNpzEHmUVi&_nc_ohc=q5Iot4nv2Z8Q7kNvwHtX8aQ&_nc_oc=AdkNVqIN5PX8U-lfXOm7VSOtuZdyk481ph8AXZG58MGAqrcLgUWyT1qdyK1KBE74oMDeaJkn-_Jbls6pFgegd77I&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=MydjM5b_lNlCkgWR2zt6qg&oh=00_AfjW_BcAFfip56w3VjJcC6Ao7JWK_gyhICvsos4j66pAJQ&oe=6924205F"),
                DanceClass("ShowCase ReSound", "Showcase", "FREE", "https://scontent.fagu4-1.fna.fbcdn.net/v/t39.30808-6/469193012_18353230372192103_4701725994456148910_n.jpg?_nc_cat=110&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGpk9gVSF5DdkCX0dHLMN2BCWo9cnbWEWEJaj1ydtYRYbE6EvUpiV8QJIjnuUEkNKlL1--L5vDhzRM-23yczRre&_nc_ohc=WD1XqRRcuFMQ7kNvwGsHqAc&_nc_oc=AdnEvkhVLMki0JNNbv903QOiCwxxUGXS5Kay82D3Tp_HuzcWspgddWKqLeGXslCYfv07G7WazLPHrdwNlqxJMxPT&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=cX0GMapNypbqUeV18ZrchA&oh=00_AfhHCPkGoujSikSxsu2JqlQcwTHBiBRFmP121zJFaJ3sLw&oe=69241E3C"),
                DanceClass("Ballet Clásico", "Ballet", "Avanzado", "https://scontent.fagu4-1.fna.fbcdn.net/v/t51.75761-15/504000700_18377514673192103_2582446249923804434_n.jpg?_nc_cat=104&ccb=1-7&_nc_sid=127cfc&_nc_eui2=AeGj6nThIGyqFD5U_Sw_dzJnTuv2n30Icd1O6_affQhx3UK0xjULBT624DnZz5qFMIekQx4i-h1zzNJizAdeCjCY&_nc_ohc=wjjN4Friyz4Q7kNvwFr2Glc&_nc_oc=AdlGaU6GKWasrkCH_GFFiqwjKFf36HipX7wOv7s0DuOL5lyXnXksDF96pMKrVHvFFsHzhHlLfQgon_P_rhvrgvxH&_nc_zt=23&_nc_ht=scontent.fagu4-1.fna&_nc_gid=OVfrEq9RgF56eWwFryQKhg&oh=00_AfjRKMAPBc11kqhz7HeyZb_MdWJCDG3AnWYvXN8NUd3jfg&oe=6924256F"),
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
        composable("login") {
            LoginScreen(
                onGoogleSignIn = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        // 3. Home Screen (Sin transiciones especiales, usa la predeterminada o fade)
        // Home
        composable("home") {
            // 1. Inicialización del ViewModel
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModelFactory(classRepository)
            )

            // 2. Accede directamente a la propiedad 'classes'.
            //    El delegado 'by mutableStateOf' ya hace que esto se recomponga automáticamente.
            val classes = homeViewModel.classes

            // NOTA: Si usas 'val classes by homeViewModel::classes' también es válido,
            // pero la forma anterior es más sencilla si la variable es pública.

            HomeScreen(
                classes = classes, // Pasar la lista directamente
                onAddClassClick = { navController.navigate("add_class") },
                onProfileClick = { navController.navigate("profile") },
                onPlaylistClick = { navController.navigate("playlists") },
                onNotificationClick = {},
                onSaveNewClass = { homeViewModel.addClass(it) }
            )
        }


        // 4. Playlists (ANIMADO: Entra desde abajo)
        composable(
            route = "playlists",
            enterTransition = {
                slideInVertically(initialOffsetY = { it }, animationSpec = tween(700)) + fadeIn(tween(700))
            },
            exitTransition = {
                slideOutVertically(targetOffsetY = { it }, animationSpec = tween(700)) + fadeOut(tween(700))
            },
            // Recomendado: Agregar animación al dar "Atrás" (pop) para que baje suavemente
            popExitTransition = {
                slideOutVertically(targetOffsetY = { it }, animationSpec = tween(700)) + fadeOut(tween(700))
            }
        ) {
            /*PlaylistScreen(
                playlists = playlistViewModel.playlists.collectAsState().value
            )*/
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
            val profileViewModel: ProfileViewModel = viewModel(
                factory = ProfileViewModelFactory(profileRepository)
            )

            // Acceso directo al delegado de estado de Compose
            val profile = profileViewModel.profile

            /*ProfileScreen(
                profile = profile,
                onEditProfileClick = { /* nav a editar */ }
            )*/
        }

        // 6. Add Class (Animación estándar de nueva pantalla)
        // Add Class
        composable("add_class") {
            // homeViewModel necesita classRepository, que está definido arriba.
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModelFactory(classRepository) // classRepository es visible aquí
            )

            AddClassScreen(
                onClassCreated = {
                    homeViewModel.addClass(it)
                    navController.popBackStack()
                },
                onDismiss = { navController.popBackStack() }
            )
        }
    }
}