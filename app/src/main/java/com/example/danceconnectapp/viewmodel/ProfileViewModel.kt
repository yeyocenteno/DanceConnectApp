package com.example.danceconnectapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.danceconnectapp.data.repository.ProfileRepository
import com.example.danceconnectapp.ui.screens.ClassPost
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


    // 🔥 Cargar perfil (propio o de otro usuario)
    fun loadProfile(userId: String? = null) {
        viewModelScope.launch {
            loading = true
            error = null

            val profileResult = profileRepository.getProfileById(userId)
            val classesResult = if (userId == null)
                profileRepository.getPublishedClasses()
            else
                Result.success(emptyList()) // Si es otro usuario

            profileResult.onSuccess { userProfile ->

                val rawClasses = classesResult.getOrDefault(emptyList())

                // Filtrar clases sin ID
                val validClasses = rawClasses.filter { !it.id.isNullOrEmpty() }

                // Mapear a ClassPost
                val mappedPosts = validClasses.map {
                    ClassPost(
                        id = it.id!!,
                        title = it.title,
                        style = it.style,
                        imageUrl = it.imageUrl
                    )
                }

                val finalProfile = userProfile.copy(
                    posts = mappedPosts,
                    postCount = mappedPosts.size,
                    isOwnProfile = if (userId == null) true else userProfile.isOwnProfile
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

        if (currentProfile.isOwnProfile) return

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
