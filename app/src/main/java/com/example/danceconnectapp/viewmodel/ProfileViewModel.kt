package com.example.danceconnectapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.danceconnectapp.data.repository.ProfileRepository
import com.example.danceconnectapp.ui.screens.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    // --- StateFlow para el perfil base ---
    private val _user = MutableStateFlow<UserProfile?>(null)
    val user = _user.asStateFlow()

    // --- Estados generales ---
    var profile by mutableStateOf<UserProfile?>(null)
        private set

    var loading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set


    // 🔥 Cargar perfil PROPIO (Incluye clases publicadas)
    // Ya no acepta userId ni tiene lógica condicional.
    // ProfileViewModel.kt
    // 🔥 Cargar perfil PROPIO (Incluye clases publicadas)
    fun loadProfile() {
        viewModelScope.launch {
            loading = true
            error = null

            val profileResult = profileRepository.getProfileById(null)
            // classesResult ahora devuelve List<DanceClass>
            val classesResult = profileRepository.getPublishedClasses()

            profileResult.onSuccess { userProfile ->

                val rawClasses = classesResult.getOrDefault(emptyList())

                // Filtrar clases sin ID (rawClasses es List<DanceClass>)
                val validClasses = rawClasses.filter { !it.id.isNullOrEmpty() }

                // 🔥 CORRECCIÓN: Usamos List<DanceClass> directamente.
                val publishedClasses = validClasses // 👈 Ya no se necesita mapeo a ClassPost

                // 🚀 ESTO ES IMPORTANTE: Actualizar el StateFlow para la navegación (user.id)
                _user.value = userProfile.copy(
                    posts = publishedClasses, // posts usa List<DanceClass>
                    postCount = publishedClasses.size
                )

                val finalProfile = userProfile.copy(
                    posts = publishedClasses, // posts usa List<DanceClass>
                    postCount = publishedClasses.size,
                )

                profile = finalProfile

            }.onFailure {
                error = it.message
            }

            loading = false
        }
    }

    // 🔥 Cargar SOLO la info base del perfil (usado en Home o Header)
    fun loadUserProfile() {
        viewModelScope.launch {
            profileRepository.getBaseProfile()
                .onSuccess { profile ->
                    _user.value = profile
                }
                .onFailure { e ->
                    error = "Error al cargar perfil: ${e.message}"
                }
        }
    }


    // 🔥 Seguir / dejar de seguir usuario
    fun toggleFollow() {
        val currentProfile = profile ?: return

        //if (currentProfile.isOwnProfile) return

        viewModelScope.launch {
            val isFollowing = currentProfile.isFollowing
            val targetId = currentProfile.id

            // Optimistic update
            profile = currentProfile.copy(
                isFollowing = !isFollowing,
                followerCount = if (isFollowing)
                    currentProfile.followerCount - 1
                else
                    currentProfile.followerCount + 1
            )

            val result = if (isFollowing)
                profileRepository.unfollowUser(targetId)
            else
                profileRepository.followUser(targetId)

            result.onFailure {
                profile = currentProfile // revertir
                error = "Error al conectar con el servidor"
            }
        }
    }


    // 🔥 Actualizar perfil
    fun updateProfile(newProfile: UserProfile, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            loading = true

            profileRepository.updateProfile(newProfile)
                .onSuccess {
                    profile = newProfile
                    _user.value = _user.value?.copy(
                        name = newProfile.name,
                        bio = newProfile.bio,
                        favoriteStyles = newProfile.favoriteStyles
                    ) ?: newProfile
                    onComplete?.invoke()
                }
                .onFailure {
                    error = it.message
                }

            loading = false
        }
    }


    // 🔥 Cerrar sesión
    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            loading = true
            error = null

            profileRepository.logout()
                .onSuccess { onSuccess() }
                .onFailure { e ->
                    error = e.message ?: "Error desconocido al cerrar sesión."
                }

            loading = false
        }
    }
}
