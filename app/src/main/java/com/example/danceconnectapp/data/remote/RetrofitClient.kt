package com.example.danceconnectapp.data.remote

import com.example.danceconnectapp.App
import com.example.danceconnectapp.data.local.UserPrefs
import com.example.danceconnectapp.data.network.DanceConnectApi
import com.example.danceconnectapp.data.remote.interceptors.AuthInterceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Content-Type", "application/json")
                .build()
            chain.proceed(request)
        }
        .addInterceptor(AuthInterceptor(UserPrefs(App.context))) // <-- AQUÍ
        .build()


    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(ApiService::class.java)
    }
}
