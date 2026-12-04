package com.example.danceconnectapp.data.repository

import android.util.Log
import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.model.DanceClass
import com.example.danceconnectapp.data.remote.ApiService
import com.example.danceconnectapp.data.remote.RetrofitClient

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

    suspend fun saveClass(newClass: DanceClass): Result<Unit> {
        return try {
            Log.d("ClassRepo", "Llamando POST classes con title=${newClass.title}, publisherId=${newClass.publisherId}, username=${newClass.publisherUsername}")
            val response = api.saveClass(newClass)
            Log.d("ClassRepo", "Respuesta POST classes: code=${response.code()}, successful=${response.isSuccessful}")
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errBody = response.errorBody()?.string()
                Log.e("ClassRepo", "Error POST /classes: ${response.code()} - $errBody")
                Result.failure(Exception("HTTP ${response.code()}: ${errBody ?: "Error al guardar"}"))
            }
        } catch (e: Exception) {
            Log.e("ClassRepo", "Excepción al guardar clase", e)
            Result.failure(e)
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