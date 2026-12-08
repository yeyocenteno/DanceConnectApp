package com.example.danceconnectapp

import com.example.danceconnectapp.data.remote.ApiService
import com.example.danceconnectapp.data.repository.fetchEvents
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class EventFeedTest {
    @Test
    fun eventsRequestUsesBackendFiltersAndPreservesServerOrder() = runBlocking {
        val requests = mutableListOf<HttpUrl>()
        val http = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            requests.add(request.url)
            val json = """[
                {"id":"upcoming", "postType":"event", "price":150.50},
                {"id":"flagged", "postType":"event", "isFree":true},
                {"id":"calculated", "postType":"event", "free":true},
                {"id":"zero", "postType":"event", "price":0},
                {"id":"unpriced", "postType":"event"},
                {"id":"class", "postType":"class", "isFree":true}
            ]"""
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(200).message("OK").body(json.toResponseBody("application/json".toMediaType()))
                .build()
        }.build()
        val api = Retrofit.Builder().baseUrl("https://example.invalid/").client(http)
            .addConverterFactory(GsonConverterFactory.create()).build().create(ApiService::class.java)

        val all = api.fetchEvents(onlyFree = false)
        val free = api.fetchEvents(onlyFree = true)

        assertEquals(listOf("upcoming", "flagged", "calculated", "zero", "unpriced"), all.map { it.id })
        assertEquals(listOf("flagged", "calculated", "zero"), free.map { it.id })
        assertEquals(listOf("/classes", "/classes"), requests.map { it.encodedPath })
        assertEquals(listOf("event", "event"), requests.map { it.queryParameter("type") })
        assertNull(requests[0].queryParameter("free"))
        assertEquals("true", requests[1].queryParameter("free"))
    }
}
