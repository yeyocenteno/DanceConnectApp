package com.example.danceconnectapp.data.remote

import com.example.danceconnectapp.data.model.DanceClass
import com.google.gson.Gson
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import com.google.gson.JsonParseException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response

private val gson = Gson()
private val jsonType = "application/json; charset=utf-8".toMediaType()

internal fun DanceClass.toClassPostBody(): RequestBody {
    val payload = gson.toJsonTree(this).asJsonObject.apply {
        remove("free")
        if (price == null) add("price", JsonNull.INSTANCE)
        if (instructorName == null) add("instructorName", JsonNull.INSTANCE)
    }
    return payload.toString().toRequestBody(jsonType)
}

internal fun Response<DanceClass>.toPublicationResult(): Result<DanceClass> {
    if (isSuccessful) {
        val published = body()?.takeUnless { it.id.isNullOrBlank() }
        return if (published != null) Result.success(published)
        else Result.failure(IllegalStateException("El servidor no devolvió la publicación creada."))
    }

    val message = errorBody()?.use { body ->
        val raw = body.string().trim()
        if (body.contentType()?.let { it.type == "text" && it.subtype == "plain" } == true) {
            raw.takeIf { it.isNotEmpty() }
        } else {
            try {
                val error = gson.fromJson(raw, JsonObject::class.java)
                sequenceOf("error", "message", "msg").firstNotNullOfOrNull { key ->
                    error?.get(key)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                        ?.asString?.trim()?.takeIf { it.isNotEmpty() }
                }
            } catch (_: JsonParseException) {
                null
            }
        }
    }
    return Result.failure(IllegalStateException(message ?: "No se pudo publicar (HTTP ${code()})."))
}
