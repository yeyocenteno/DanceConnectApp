package com.example.danceconnectapp.data.remote.interceptors

import com.example.danceconnectapp.data.local.UserPrefs
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val prefs: UserPrefs
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = prefs.getTokenSync()

        val request = if (!token.isNullOrEmpty()) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }

        return chain.proceed(request)
    }
}
