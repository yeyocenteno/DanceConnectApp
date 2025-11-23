package com.example.danceconnectapp.data.api

import android.util.Log
import com.example.danceconnectapp.data.local.UserPrefs
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val userPrefs: UserPrefs
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        // 1. Obtenemos la petición original que se iba a enviar
        val originalRequest = chain.request()

        // 2. Obtenemos el token de forma SINCRÓNICA
        // (Usamos el método getTokenSync que creamos para evitar problemas con corrutinas aquí)
        var token = userPrefs.getTokenSync()

        // 🔥 CORRECCIÓN: Eliminar comillas dobles si se guardaron por error
        token = token.replace("\"", "").trim()

        // 🔥 LOG CRUCIAL DE DEPURACIÓN 🔥
        Log.d("AuthInterceptor", "Token a enviar: $token")

        // 3. Construimos la nueva petición
        val newRequest = if (token.isNotEmpty()) {
            // Si hay token, clonamos la petición y le agregamos el Header
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            // Si no hay token (ej. login), enviamos la petición tal cual
            originalRequest
        }

        // 4. Dejamos que la petición continúe su camino al servidor
        return chain.proceed(newRequest)
    }
}