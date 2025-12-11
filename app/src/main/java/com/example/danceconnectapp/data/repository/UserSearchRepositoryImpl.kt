package com.example.danceconnectapp.data.repository

import com.example.danceconnectapp.data.remote.ApiService // 🔥 USAMOS EL API SERVICE PRINCIPAL
import com.example.danceconnectapp.ui.screens.SearchUser
import com.example.danceconnectapp.ui.viewmodel.UserSearchRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserSearchRepositoryImpl(
    // 🔥 Ahora recibimos la interfaz principal ApiService
    private val apiService: ApiService
) : UserSearchRepository {

    override suspend fun searchUsersByUsername(query: String): List<SearchUser> = withContext(Dispatchers.IO) {
        // Ejecuta la nueva función que agregaste a ApiService
        val apiResults = apiService.searchUsersByUsername(query)

        // Mapea los DTO del API a los modelos de la UI (SearchUser)
        return@withContext apiResults.map { dto ->
            SearchUser(
                id = dto.id,
                username = dto.username,
                imageUrl = dto.profileImageUrl // Usa la URL de la imagen del DTO
            )
        }
    }
}