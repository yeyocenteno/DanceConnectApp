package com.example.danceconnectapp.data.di

import com.example.danceconnectapp.App
import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.remote.ApiService
import com.example.danceconnectapp.data.remote.RetrofitClient
import com.example.danceconnectapp.data.repository.AuthRepository
import com.example.danceconnectapp.data.repository.ClassRepository
import com.example.danceconnectapp.data.repository.PlaylistRepository
import com.example.danceconnectapp.data.repository.ProfileRepository

object AppModule {

    // CONTEXTO
    private val context = App.context

    // PREFS
    val userPrefs: UserPrefs by lazy {
        UserPrefs(context)
    }

    // API
    val api: ApiService by lazy {
        RetrofitClient.api
    }

    // REPOS
    val authRepository: AuthRepository by lazy {
        AuthRepository(userPrefs)
    }

    val classRepository: ClassRepository by lazy {
        ClassRepository(userPrefs)
    }

    val playlistRepository: PlaylistRepository by lazy {
        PlaylistRepository(userPrefs)
    }

    val profileRepository: ProfileRepository by lazy {
        ProfileRepository(userPrefs)
    }
}
