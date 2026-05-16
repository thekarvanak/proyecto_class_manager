package com.example.primerlabcompose.data.model

// ── Modelos de estado para pantallas de autenticación ─────────────────────────

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loginSuccess: Boolean = false
)

data class SignUpUiState(
    val name: String = "",
    val lastName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registrationSuccess: Boolean = false
)

data class ForgotPasswordUiState(
    val email: String = "",
    val isLoading: Boolean = false,
    val messageSent: Boolean = false,
    val errorMessage: String? = null
)
