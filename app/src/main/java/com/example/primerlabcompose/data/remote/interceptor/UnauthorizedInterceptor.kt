package com.example.primerlabcompose.data.remote.interceptor

import com.example.primerlabcompose.data.local.preferences.TokenDataStore
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Si el backend responde 401 se limpia el token local para forzar reautenticación.
 */
class UnauthorizedInterceptor @Inject constructor(
    private val tokenDataStore: TokenDataStore
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        if (response.code == 401) {
            runBlocking { tokenDataStore.clearToken() }
        }
        return response
    }
}

