package com.example.danceconnectapp.ui.screens.editprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.danceconnectapp.data.DanceStyles
import com.example.danceconnectapp.ui.screens.UserProfile
import com.example.danceconnectapp.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel
) {
    val profile = viewModel.profile
    val loading = viewModel.loading
    val error = viewModel.error

    // -------------------------
    //  Estados locales
    // -------------------------
    var name by remember { mutableStateOf(profile?.name ?: "") }
    var bio by remember { mutableStateOf(profile?.bio ?: "") }

    // Estilos disponibles (puedes cambiarlos según tu backend)
    val availableStyles = DanceStyles.all

    var favoriteStyles by remember {
        mutableStateOf(profile?.favoriteStyles ?: emptyList())
    }

    LaunchedEffect(profile) {
        if (profile != null) {
            name = profile.name.orEmpty()
            bio = profile.bio.orEmpty()
            favoriteStyles = profile.favoriteStyles ?: emptyList()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar perfil") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                // EditProfileScreen.kt - Dentro de TopAppBar actions
                actions = {
                    IconButton(
                        onClick = {
                            // 💡 Se recomienda verificar profile, pero también se puede
                            // usar una variable temporal para asegurar que se ejecute la lógica
                            // incluso si el perfil base es nulo, aunque el ViewModel espera un UserProfile completo.

                            // Si profile es nulo, la actualización fallará en el ViewModel,
                            // o necesitas un UserProfile base para hacer la copia.

                            val baseProfile = profile // Usamos el perfil cargado

                            if (baseProfile != null) {
                                val updated = baseProfile.copy(
                                    name = name,
                                    bio = bio,
                                    favoriteStyles = favoriteStyles
                                )
                                viewModel.updateProfile(updated) {
                                    // 🔥 Volver a cargar para que Home, Profile y Header se actualicen
                                    viewModel.loadProfile()
                                    navController.popBackStack()
                                }
                            } else {
                                // Opcional: Manejar el caso de que el perfil sea nulo.
                                // Por ejemplo, mostrar un Toast o un error.
                                //viewModel.error("No se pudo cargar el perfil base para actualizar.")
                            }
                        }
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Guardar")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {

                    // -------------------------
                    // NOMBRE
                    //-------------------------
                    Text("Nombre", fontSize = 16.sp, color = Color.Black)
                    Spacer(Modifier.height(6.dp))

                    BasicTextField(
                        value = name,
                        onValueChange = { name = it },
                        textStyle = TextStyle(fontSize = 16.sp, color = Color.Black),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF1F1F1))
                            .padding(12.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    // -------------------------
                    // BIOGRAFÍA
                    //-------------------------
                    Text("Biografía", fontSize = 16.sp, color = Color.Black)
                    Spacer(Modifier.height(6.dp))

                    BasicTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        textStyle = TextStyle(fontSize = 16.sp, color = Color.Black),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF1F1F1))
                            .padding(12.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    // -------------------------
                    // ESTILOS FAVORITOS
                    //-------------------------
                    Text("Estilos Favoritos", fontSize = 16.sp, color = Color.Black)
                    Spacer(Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableStyles.forEach { style ->
                            val selected = favoriteStyles.contains(style)

                            FilterChip(
                                selected = selected,
                                onClick = {
                                    favoriteStyles = if (selected) {
                                        favoriteStyles - style
                                    } else {
                                        favoriteStyles + style
                                    }
                                },
                                label = { Text(style) }
                            )
                        }
                    }

                    if (error != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "⚠️ Error: $error",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
