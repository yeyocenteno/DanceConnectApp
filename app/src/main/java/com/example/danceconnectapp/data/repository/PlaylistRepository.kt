package com.example.danceconnectapp.data.repository

import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.remote.ApiService
import com.example.danceconnectapp.data.remote.RetrofitClient
import com.example.danceconnectapp.viewmodel.PlaylistViewModel

class PlaylistRepository(
    private val prefs: UserPrefs
) {
    private val api = RetrofitClient.api


    suspend fun searchPlaylists(query: String): Result<List<PlaylistViewModel>> {
        return try {
            val response = api.searchSpotifyPlaylist(query)
            Result.success(response.playlists)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
