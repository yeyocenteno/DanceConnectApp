package com.example.danceconnectapp.data.repository

import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.remote.ApiService
import com.example.danceconnectapp.data.remote.RetrofitClient
import com.example.danceconnectapp.ui.screens.DanceClass

class ClassRepository(
    private val prefs: UserPrefs
) {
    private val api = RetrofitClient.api


    suspend fun getAllClasses(): Result<List<DanceClass>> {
        return try {
            Result.success(api.getAllClasses())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveClass(newClass: DanceClass): Result<Unit> {
        return try {
            api.saveClass(newClass)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteClass(id: String): Result<Unit> {
        return try {
            api.deleteClass(id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
