package com.example.danceconnectapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.danceconnectapp.data.repository.ProfileRepository
import com.example.danceconnectapp.ui.screens.UserProfile
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val profileRepo: ProfileRepository
) : ViewModel() {

    var profile by mutableStateOf<UserProfile?>(null)
        private set

    var loading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    fun loadProfile() {
        viewModelScope.launch {
            loading = true
            error = null
            profileRepo.getProfile().onSuccess { p ->
                profile = p
            }.onFailure {
                error = it.message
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
