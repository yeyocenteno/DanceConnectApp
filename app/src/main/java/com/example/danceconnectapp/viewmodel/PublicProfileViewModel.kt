package com.example.danceconnectapp.viewmodel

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

    fun toggleFollow(userId: String) {
        viewModelScope.launch {
            try {
                val response = api.toggleFollowUser(userId)
                if (response.isSuccessful) {
                    profile = profile?.copy(
                        isFollowing = !profile!!.isFollowing,
                        followerCount =
                            if (profile!!.isFollowing) profile!!.followerCount - 1
                            else profile!!.followerCount + 1
                    )
                }
            } catch (_: Exception) { }
        }
    }
}
