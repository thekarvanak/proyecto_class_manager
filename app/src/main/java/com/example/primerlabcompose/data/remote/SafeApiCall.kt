package com.example.primerlabcompose.data.remote

import com.google.gson.Gson
import com.google.gson.JsonObject
import retrofit2.Response

suspend fun <T> safeApiCall(call: suspend () -> Response<T>): NetworkResult<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                NetworkResult.Success(body)
            } else {
                NetworkResult.Error("Respuesta vacia del servidor", response.code())
            }
        } else {
            val backendMessage = parseBackendError(response)
            NetworkResult.Error(
                message = ApiErrorMapper.messageFor(
                    response.code(),
                    backendMessage ?: "Error HTTP ${response.code()}"
                ),
                code = response.code()
            )
        }
    } catch (e: Exception) {
        NetworkResult.Error(e.message ?: "Error de red")
    }
}

suspend fun safeApiCallUnit(call: suspend () -> Response<Unit>): NetworkResult<Unit> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            NetworkResult.Success(Unit)
        } else {
            val backendMessage = parseBackendError(response)
            NetworkResult.Error(
                message = ApiErrorMapper.messageFor(
                    response.code(),
                    backendMessage ?: "Error HTTP ${response.code()}"
                ),
                code = response.code()
            )
        }
    } catch (e: Exception) {
        NetworkResult.Error(e.message ?: "Error de red")
    }
}

private fun <T> parseBackendError(response: Response<T>): String? {
    val raw = response.errorBody()?.string()?.trim().orEmpty()
    if (raw.isBlank()) return null

    return try {
        val json = Gson().fromJson(raw, JsonObject::class.java)
        when {
            json.has("message") -> json.get("message")?.asString
            json.has("error") -> json.get("error")?.asString
            json.has("detail") -> json.get("detail")?.asString
            else -> raw
        }
    } catch (_: Exception) {
        raw
    }
}

