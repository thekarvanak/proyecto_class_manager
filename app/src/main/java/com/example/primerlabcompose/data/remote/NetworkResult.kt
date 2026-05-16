package com.example.primerlabcompose.data.remote

sealed interface NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>
    data class Error(val message: String, val code: Int? = null) : NetworkResult<Nothing>
}

object ApiErrorMapper {
    fun messageFor(code: Int, fallback: String): String = when (code) {
        400 -> if (fallback.startsWith("Error HTTP")) "Solicitud invalida: revisa los datos enviados" else fallback
        401 -> "No autorizado"
        404 -> "Recurso no encontrado"
        409 -> "Conflicto: el recurso ya existe o esta duplicado"
        else -> fallback
    }
}

