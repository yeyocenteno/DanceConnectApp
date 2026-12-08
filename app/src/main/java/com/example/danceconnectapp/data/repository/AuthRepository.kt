package com.example.danceconnectapp.data.repository

import android.util.Log
import com.example.danceconnectapp.data.remote.RetrofitClient
import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.model.GoogleLoginRequest
import com.example.danceconnectapp.data.model.LoginResponse
import com.example.danceconnectapp.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// 🔥 NUEVO: Clase de resultado para el ViewModel
data class LoginResult(
    val isSuccess: Boolean,
    val isNewUser: Boolean = false,
    val error: String? = null
)

class AuthRepository(
    private val prefs: UserPrefs
) {
    // Instancia de la API
    private val api = RetrofitClient.api


    /**
     * Realiza el login con Google enviando el ID Token al backend.
     * Si es exitoso, guarda el token de sesión localmente.
     */
    suspend fun loginWithGoogle(idToken: String): LoginResult {
        return withContext(Dispatchers.IO) {
            try {
                val request = GoogleLoginRequest(idToken = idToken)
                val response = api.loginWithGoogle(request)

                if (response.isSuccessful && response.body() != null) {
                    val loginData = response.body()!!

                    prefs.saveAuthToken(loginData.accessToken)
                    prefs.saveUserId(loginData.userId)
                    prefs.saveUserEmail(loginData.email)


                    loginData.name?.let { prefs.saveUsername(it) }
                    //loginData.?.let { prefs.saveProfilePictureUrl(it) }

                    // 🔥 Retornar el estado del login y si es un usuario nuevo
                    LoginResult(isSuccess = true, isNewUser = loginData.isNewUser)
                } else {
                    Log.e("AuthRepository", "Error en login: HTTP ${response.code()}")
                    LoginResult(isSuccess = false, error = "Error en login: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("AuthRepository", "Error al conectar con el servicio de login.")
                LoginResult(isSuccess = false, error = e.message)
            }
        }
    }

    suspend fun completeInitialSetup(username: String, favoriteStyles: List<String>): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val request = ApiService.InitialSetupRequest(username, favoriteStyles)
                val response = api.completeInitialSetup(request)

                if (response.isSuccessful) {
                    return@withContext true
                } else {
                    Log.e("AuthRepository", "Error al guardar configuración: HTTP ${response.code()}")
                    return@withContext false
                }
            } catch (_: Exception) {
                Log.e("AuthRepository", "Error de conexión al guardar configuración.")
                return@withContext false
            }
        }
    }


    /**
     * Cierra la sesión borrando los datos locales.
     */
    suspend fun logout() {
        withContext(Dispatchers.IO) {
            prefs.clearAuthData()
            // Opcional: Llamar a un endpoint de logout en el backend si existe
        }
    }



    /**
     * Verifica si hay un token guardado.
     * DEBE ser 'suspend' porque leer de DataStore toma tiempo.
     */
    suspend fun isUserLoggedIn(): Boolean { // <--- Agrega 'suspend' aquí
        return prefs.getAuthToken().isNotEmpty()
    }
}