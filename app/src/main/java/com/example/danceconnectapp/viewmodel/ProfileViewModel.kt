package com.example.danceconnectapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.danceconnectapp.data.repository.ProfileRepository
import com.example.danceconnectapp.ui.screens.ClassPost
import com.example.danceconnectapp.ui.screens.UserProfile
import kotlinx.coroutines.launch
import kotlin.String

class ProfileViewModel(
    private val profileRepo: ProfileRepository
) : ViewModel() {

    var profile by mutableStateOf<UserProfile?>(null)
        private set

    var loading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    // 🔥 MODIFICACIÓN CLAVE: Ahora cargamos Perfil + Clases
    // 🔥 MODIFICACIÓN CLAVE: Mapear DanceClass a ClassPost antes de la asignación
    fun loadProfile() {
        viewModelScope.launch {
            loading = true
            error = null

            val profileResult = profileRepo.getBaseProfile()
            val classesResult = profileRepo.getPublishedClasses()

            profileResult.onSuccess { baseProfile ->
                classesResult.onSuccess { publishedClasses ->

                    // 1. 🔥 Mapear de List<DanceClass> a List<ClassPost>
                    val mappedPosts = publishedClasses.map { danceClass ->
                        ClassPost(
                            id = danceClass.id, // Asume que tienen el mismo campo
                            title = danceClass.title,
                            style = danceClass.style,
                            imageUrl = danceClass.imageUrl, // Asume que tienen el mismo campo
                            //publisherId = danceClass.
                        // Mapea cualquier otro campo que ClassPost espere


                        )
                    }

                    // 2. Asignar el resultado mapeado
                    profile = baseProfile.copy(
                        posts = mappedPosts, // <-- Aquí se usa la lista mapeada
                        postCount = mappedPosts.size
                    )
                }.onFailure {
                    error = it.message ?: "Error al cargar las clases publicadas."
                }
            }.onFailure {
                error = it.message ?: "Error al cargar la información del perfil."
            }

            loading = false
        }
    }

    fun updateProfile(newProfile: UserProfile, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            loading = true
            profileRepo.updateProfile(newProfile).onSuccess {
                profile = newProfile
                onComplete?.invoke()
            }.onFailure {
                error = it.message
            }
            loading = false
        }
    }

    // 🔥 NUEVA FUNCIÓN: Cerrar Sesión
    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            loading = true
            error = null
            profileRepo.logout().onSuccess {
                // Si el logout fue exitoso (el token se borró localmente)
                onSuccess() // <--- Llama al callback para la navegación
            }.onFailure {
                error = it.message ?: "Error desconocido al cerrar sesión."
            }
            loading = false
        }
    }
}
