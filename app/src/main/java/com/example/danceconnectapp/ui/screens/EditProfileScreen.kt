package com.example.danceconnectapp.ui.screens.editprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.danceconnectapp.data.ArtDisciplines
import com.example.danceconnectapp.viewmodel.ProfileViewModel

private const val MAX_FAVORITE_DISCIPLINES = 2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel
) {
    val profile = viewModel.profile
    val loading = viewModel.loading
    val error = viewModel.error

    var name by remember { mutableStateOf(profile?.name ?: "") }
    var bio by remember { mutableStateOf(profile?.bio ?: "") }

    val availableDisciplines = remember { ArtDisciplines.all.map { it.name } }

    var favoriteDisciplines by remember {
        mutableStateOf((profile?.favoriteStyles ?: emptyList()).take(MAX_FAVORITE_DISCIPLINES))
    }

    LaunchedEffect(Unit) {
        if (profile == null) {
            viewModel.loadProfile()
        }
    }

    LaunchedEffect(profile) {
        if (profile != null) {
            name = profile.name.orEmpty()
            bio = profile.bio.orEmpty()
            favoriteDisciplines = (profile.favoriteStyles ?: emptyList()).take(MAX_FAVORITE_DISCIPLINES)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar perfil") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(
                        enabled = !loading && profile != null,
                        onClick = {
                            val baseProfile = profile ?: return@IconButton
                            val cleanedDisciplines = favoriteDisciplines
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }
                                .take(MAX_FAVORITE_DISCIPLINES)

                            val updated = baseProfile.copy(
                                name = name.trim(),
                                bio = bio,
                                favoriteStyles = cleanedDisciplines
                            )

                            viewModel.updateProfile(updated) {
                                viewModel.loadProfile()
                                navController.popBackStack()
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
                    Text("Nombre", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(6.dp))

                    BasicTextField(
                        value = name,
                        onValueChange = { name = it },
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
                        textStyle = TextStyle(fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(12.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    Text("Biografía", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(6.dp))

                    BasicTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
                        textStyle = TextStyle(fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(12.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Disciplinas Favoritas",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${favoriteDisciplines.size}/$MAX_FAVORITE_DISCIPLINES",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Text(
                        text = "Elige hasta 2 disciplinas para personalizar tu pestaña \"Para ti\".",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableDisciplines.forEach { discipline ->
                            val selected = favoriteDisciplines.contains(discipline)
                            val canSelectMore = favoriteDisciplines.size < MAX_FAVORITE_DISCIPLINES

                            FilterChip(
                                selected = selected,
                                enabled = selected || canSelectMore,
                                onClick = {
                                    favoriteDisciplines = when {
                                        selected -> favoriteDisciplines - discipline
                                        canSelectMore -> favoriteDisciplines + discipline
                                        else -> favoriteDisciplines
                                    }
                                },
                                label = { Text(discipline) },
                                leadingIcon = if (selected) {
                                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                )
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
