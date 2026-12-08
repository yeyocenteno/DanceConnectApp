package com.example.danceconnectapp.data.repository

import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.data.remote.ApiService
import com.example.danceconnectapp.data.remote.RetrofitClient
import com.example.danceconnectapp.data.remote.toClassPostBody
import com.example.danceconnectapp.data.remote.toPublicationResult
import kotlinx.coroutines.CancellationException

class ClassRepository(
    private val prefs: UserPrefs // Aunque no se use directamente aquí, se mantiene por el patrón
) {
    private val api = RetrofitClient.api
    // 🔥 INSTANCIA DE FIREBASE STORAGE
    //private val storage = FirebaseStorage.getInstance()
    // Define el placeholder si no hay imagen
    private val IMAGE_PLACEHOLDER = "https://via.placeholder.com/600x400.png?text=DanceConnect" // Usar tu placeholder real


    // 🔥 NUEVA FUNCIÓN: Obtener una clase por ID (Necesaria para ClassViewModel)
    suspend fun getClass(id: String): Result<DanceClass> {
        return try {
            // Llama al endpoint GET /classes/{id}
            Result.success(api.getClass(id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllClasses(): Result<List<DanceClass>> {
        return try {
            // Llama al endpoint GET /classes
            Result.success(api.getAllClasses())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getEvents(onlyFree: Boolean): Result<List<DanceClass>> = try {
        Result.success(api.fetchEvents(onlyFree))
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (failure: Exception) {
        Result.failure(failure)
    }

    suspend fun saveClass(newClass: DanceClass): Result<DanceClass> {
        return try {
            api.saveClass(newClass.toClassPostBody()).toPublicationResult()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            Result.failure(IllegalStateException("No se pudo completar la publicación. Intenta de nuevo."))
        }
    }

    suspend fun deleteClass(id: String): Result<Unit> {
        return try {
            // Llama al endpoint DELETE /classes/{id}
            api.deleteClass(id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

internal suspend fun ApiService.fetchEvents(onlyFree: Boolean): List<DanceClass> =
    getAllClasses(type = "event", free = true.takeIf { onlyFree })
        .filter { it.isEvent && !it.id.isNullOrBlank() && (!onlyFree || it.isComplimentary) }
