package com.example.primerlabcompose.data.remote.interceptor

import com.example.primerlabcompose.data.local.preferences.TokenDataStore
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor @Inject constructor(
    private val tokenDataStore: TokenDataStore
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath
        val isPublicEndpoint = path.startsWith("/api/auth") || path == "/health"

        if (isPublicEndpoint) {
            return chain.proceed(original)
        }

        val token = runBlocking { tokenDataStore.fetchToken() }
        val request = if (token.isNullOrBlank()) {
            original
        } else {
            original.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        }

        return chain.proceed(request)
    }
}

