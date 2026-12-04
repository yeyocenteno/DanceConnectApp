package com.example.danceconnectapp.data.remote

import android.content.Context
import com.example.danceconnectapp.data.api.AuthInterceptor
import com.example.danceconnectapp.data.local.UserPrefs
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit // Importar TimeUnit

object RetrofitClient {
    // Asegúrate de que esta URL sea accesible desde el emulador (ej. 10.0.2.2) o dispositivo físico
    private const val BASE_URL = "https://danceconnect-db-production-23ae5bf4.up.railway.app/"

    // Variable para guardar la instancia
    private var apiService: ApiService? = null

    // Método para obtener la API. Requiere contexto la primera vez para inicializar UserPrefs
    fun getApi(context: Context): ApiService {
        if (apiService == null) {
            // 1. Crear UserPrefs
            val userPrefs = UserPrefs(context)

            // 2. Crear el Interceptor con UserPrefs
            val authInterceptor = AuthInterceptor(userPrefs)

            // 3. Configurar OkHttpClient con el interceptor y los TIMEOUTS AUMENTADOS
            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                // Aumentamos los timeouts a 30 segundos
                .readTimeout(30, TimeUnit.SECONDS)     // Tiempo para esperar datos del servidor
                .connectTimeout(30, TimeUnit.SECONDS)  // Tiempo para establecer la conexión inicial
                .writeTimeout(30, TimeUnit.SECONDS)    // Tiempo para enviar datos al servidor
                .build()

            // 4. Configurar Retrofit
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            apiService = retrofit.create(ApiService::class.java)
        }
        return apiService!!
    }

    // Propiedad de acceso rápido (Solo usar si ya se llamó a getApi(context) antes)
    // Esto es útil si en algún repositorio no quieres pasar el contexto,
    // pero asegúrate de haber inicializado antes en AppNavigation o Application.
    val api: ApiService
        get() = apiService ?: throw IllegalStateException("ERROR: Debes llamar a RetrofitClient.getApi(context) primero en tu MainActivity o AppNavigation")
}