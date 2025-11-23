package com.example.danceconnectapp.data.repository

import android.util.Log
import com.example.danceconnectapp.data.remote.RetrofitClient
import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.model.GoogleLoginRequest
import com.example.danceconnectapp.data.model.LoginResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(
    private val prefs: UserPrefs
) {
    // Instancia de la API
    private val api = RetrofitClient.api


    /**
     * Realiza el login con Google enviando el ID Token al backend.
     * Si es exitoso, guarda el token de sesión localmente.
     */
    suspend fun loginWithGoogle(idToken: String): Result<Unit> {
        // Ejecutamos en el contexto IO para no bloquear el hilo principal (aunque Retrofit ya lo hace, es buena práctica ser explícito)
        return withContext(Dispatchers.IO) {
            try {
                // 1. Crear el objeto de solicitud
                val request = GoogleLoginRequest(idToken = idToken)

                // 2. Llamar a la API
                val response = api.loginWithGoogle(request)

                // 3. Verificar si la respuesta fue exitosa (HTTP 200-299)
                if (response.isSuccessful && response.body() != null) {
                    val loginData = response.body()!!

                    // 4. Guardar token y datos del usuario en local (UserPrefs)
                    prefs.saveAuthToken(loginData.accessToken)
                    prefs.saveUserId(loginData.userId)
                    prefs.saveUserEmail(loginData.email)


                    Log.d("AuthRepository", "Login exitoso para: ${loginData.email}")

                    // Retornamos éxito (Unit porque no necesitamos devolver datos a la UI, solo confirmar que pasó)
                    Result.success(Unit)
                } else {
                    // Manejo de errores del servidor (ej. 401, 500)
                    val errorMsg = response.errorBody()?.string() ?: "Error desconocido del servidor"
                    Log.e("AuthRepository", "Error en login: $errorMsg")
                    Result.failure(Exception("Error en login: ${response.code()}"))
                }
            } catch (e: Exception) {
                // Manejo de errores de red (sin internet, timeout, etc.)
                Log.e("AuthRepository", "Excepción de red: ${e.message}")
                Result.failure(e)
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