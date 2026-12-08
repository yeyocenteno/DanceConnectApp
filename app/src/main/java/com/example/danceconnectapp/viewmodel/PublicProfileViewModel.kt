package com.example.danceconnectapp.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.danceconnectapp.data.remote.ApiService
import com.example.danceconnectapp.ui.screens.UserProfile
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue


class PublicProfileViewModel(
    private val api: ApiService
) : ViewModel() {

    var profile by mutableStateOf<UserProfile?>(null)
        private set

    var loading by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)

    fun loadUserProfile(userId: String) {
        viewModelScope.launch {
            loading = true
            error = null

            try {
                val response = api.getUserProfile(userId)
                if (response.isSuccessful) {
                    profile = response.body()
                } else {
                    error = "No se pudo cargar el perfil"
                }
            } catch (e: Exception) {
                error = e.message
            }

            loading = false
        }
    }

    // PublicProfileViewModel.kt

    // PublicProfileViewModel.kt (función toggleFollow)

    fun toggleFollow(userId: String) {
        val currentProfile = profile ?: return

        // 2. Determinar el estado antes del cambio
        val wasFollowing = currentProfile.isFollowing

        // 3. 🚀 ACTUALIZACIÓN OPTIMISTA (se mantiene)
        profile = currentProfile.copy(
            isFollowing = !wasFollowing,
            followerCount =
                if (wasFollowing) currentProfile.followerCount - 1
                else currentProfile.followerCount + 1
        )

        viewModelScope.launch {
            try {
                // 4. Llamada al backend basada en el estado ANTES del cambio
                val response = if (wasFollowing) {
                    api.unfollowUser(userId) // 👈 USAR DELETE para dejar de seguir
                } else {
                    api.followUser(userId) // 👈 USAR POST para seguir
                }

                if (!response.isSuccessful) {
                    // 5. Reversión si la API falla
                    profile = currentProfile
                    val code = response.code()
                    Log.e("FOLLOW_ERROR", "Error al actualizar seguimiento: HTTP $code")
                    error = "Fallo al actualizar el seguimiento. Código: $code" // Mostrar el código de error
                }
                // Si es successful, el estado optimista se mantiene.

            } catch (e: Exception) {
                // 5. Reversión si hay una excepción de red
                profile = currentProfile
                error = "Error de red al actualizar: ${e.message}"
            }
        }
    }
}
