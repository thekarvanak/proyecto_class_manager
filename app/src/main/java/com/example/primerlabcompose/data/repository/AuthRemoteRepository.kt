package com.example.primerlabcompose.data.repository

import com.example.primerlabcompose.data.local.preferences.TokenDataStore
import com.example.primerlabcompose.data.remote.NetworkResult
import com.example.primerlabcompose.data.remote.api.ClassManagerApiService
import com.example.primerlabcompose.data.remote.model.AuthResponse
import com.example.primerlabcompose.data.remote.model.ForgotPasswordRequest
import com.example.primerlabcompose.data.remote.model.HealthResponse
import com.example.primerlabcompose.data.remote.model.LoginRequest
import com.example.primerlabcompose.data.remote.model.RegisterRequest
import com.example.primerlabcompose.data.remote.safeApiCall
import com.example.primerlabcompose.data.remote.safeApiCallUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class AuthRemoteRepository @Inject constructor(
    private val api: ClassManagerApiService,
    private val tokenDataStore: TokenDataStore
) {
    val tokenFlow: Flow<String?> = tokenDataStore.tokenFlow

    suspend fun healthCheck(): NetworkResult<HealthResponse> = safeApiCall { api.healthCheck() }

    suspend fun register(body: RegisterRequest): NetworkResult<AuthResponse> {
        val result = safeApiCall { api.register(body) }
        if (result is NetworkResult.Success) {
            tokenDataStore.saveToken(result.data.token)
        }
        return result
    }

    suspend fun login(body: LoginRequest): NetworkResult<AuthResponse> {
        val result = safeApiCall { api.login(body) }
        if (result is NetworkResult.Error && result.code == 401) {
            return NetworkResult.Error(
                message = "Correo o contraseña incorrectos",
                code = result.code
            )
        }
        if (result is NetworkResult.Success) {
            tokenDataStore.saveToken(result.data.token)
        }
        return result
    }

    suspend fun forgotPassword(email: String): NetworkResult<Unit> =
        safeApiCallUnit { api.forgotPassword(ForgotPasswordRequest(email)) }

    suspend fun logout() {
        tokenDataStore.clearToken()
    }
}

