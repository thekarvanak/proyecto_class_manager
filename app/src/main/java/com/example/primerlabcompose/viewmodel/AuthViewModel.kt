package com.example.primerlabcompose.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.primerlabcompose.data.local.preferences.AuthPreferencesManager
import com.example.primerlabcompose.data.model.ForgotPasswordUiState
import com.example.primerlabcompose.data.model.LoginUiState
import com.example.primerlabcompose.data.model.SignUpUiState
import com.example.primerlabcompose.data.remote.NetworkResult
import com.example.primerlabcompose.data.remote.model.LoginRequest
import com.example.primerlabcompose.data.remote.model.RegisterRequest
import com.example.primerlabcompose.data.repository.AuthRemoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authPreferencesManager: AuthPreferencesManager,
    private val authRemoteRepository: AuthRemoteRepository
) : ViewModel() {

    // ── Login ─────────────────────────────────────────────────────────────────
    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    // ── Sign Up ───────────────────────────────────────────────────────────────
    private val _signUpState = MutableStateFlow(SignUpUiState())
    val signUpState: StateFlow<SignUpUiState> = _signUpState.asStateFlow()

    // ── Forgot Password ───────────────────────────────────────────────────────
    private val _forgotState = MutableStateFlow(ForgotPasswordUiState())
    val forgotState: StateFlow<ForgotPasswordUiState> = _forgotState.asStateFlow()

    fun isLoggedIn(): Boolean = authPreferencesManager.isLoggedIn()

    // ── Login actions ─────────────────────────────────────────────────────────

    fun onLoginEmailChanged(value: String) {
        _loginState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onLoginPasswordChanged(value: String) {
        _loginState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onToggleLoginPasswordVisibility() {
        _loginState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onLogin() {
        val state = _loginState.value
        if (state.email.isBlank()) {
            _loginState.update { it.copy(errorMessage = "El correo electrónico es obligatorio") }
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(state.email).matches()) {
            _loginState.update { it.copy(errorMessage = "Ingresa un correo electrónico válido") }
            return
        }
        if (state.password.length < 6) {
            _loginState.update { it.copy(errorMessage = "La contraseña debe tener al menos 6 caracteres") }
            return
        }

        viewModelScope.launch {
            _loginState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRemoteRepository.login(LoginRequest(state.email, state.password))) {
                is NetworkResult.Success -> {
                    val user = result.data.user
                    val fullName = "${user.name} ${user.lastName}".trim().ifBlank { state.email.substringBefore("@") }
                    authPreferencesManager.saveSession(name = fullName, email = user.email)
                    _loginState.update { it.copy(isLoading = false, loginSuccess = true) }
                }

                is NetworkResult.Error -> {
                    _loginState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    // ── Sign Up actions ───────────────────────────────────────────────────────

    fun onSignUpNameChanged(value: String) {
        _signUpState.update { it.copy(name = value, errorMessage = null) }
    }

    fun onSignUpLastNameChanged(value: String) {
        _signUpState.update { it.copy(lastName = value, errorMessage = null) }
    }

    fun onSignUpEmailChanged(value: String) {
        _signUpState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onSignUpPasswordChanged(value: String) {
        _signUpState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onSignUpConfirmPasswordChanged(value: String) {
        _signUpState.update { it.copy(confirmPassword = value, errorMessage = null) }
    }

    fun onToggleSignUpPasswordVisibility() {
        _signUpState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onToggleSignUpConfirmPasswordVisibility() {
        _signUpState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun onSignUp() {
        val s = _signUpState.value
        val normalizedName = s.name.trim()
        val normalizedLastName = s.lastName.trim()
        val normalizedEmail = s.email.trim().lowercase()

        if (normalizedName.isBlank()) {
            _signUpState.update { it.copy(errorMessage = "El nombre es obligatorio") }
            return
        }
        if (normalizedLastName.isBlank()) {
            _signUpState.update { it.copy(errorMessage = "El apellido es obligatorio") }
            return
        }
        if (normalizedEmail.isBlank()) {
            _signUpState.update { it.copy(errorMessage = "El correo electrónico es obligatorio") }
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches()) {
            _signUpState.update { it.copy(errorMessage = "Ingresa un correo electrónico válido") }
            return
        }
        if (s.password.length < 6) {
            _signUpState.update { it.copy(errorMessage = "La contraseña debe tener al menos 6 caracteres") }
            return
        }
        if (s.password != s.confirmPassword) {
            _signUpState.update { it.copy(errorMessage = "Las contraseñas no coinciden") }
            return
        }

        viewModelScope.launch {
            _signUpState.update { it.copy(isLoading = true, errorMessage = null) }
            val request = RegisterRequest(
                name = normalizedName,
                lastName = normalizedLastName,
                email = normalizedEmail,
                password = s.password
            )

            when (val result = authRemoteRepository.register(request)) {
                is NetworkResult.Success -> {
                    val user = result.data.user
                    val fullName = "${user.name} ${user.lastName}".trim().ifBlank { s.email.substringBefore("@") }
                    authPreferencesManager.saveSession(name = fullName, email = user.email)
                    _signUpState.update { it.copy(isLoading = false, registrationSuccess = true) }
                }

                is NetworkResult.Error -> {
                    _signUpState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    // ── Forgot Password actions ───────────────────────────────────────────────

    fun onForgotEmailChanged(value: String) {
        _forgotState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onSendRecoveryEmail(): Boolean {
        val s = _forgotState.value
        if (s.email.isBlank()) {
            _forgotState.update { it.copy(errorMessage = "El correo electrónico es obligatorio") }
            return false
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(s.email).matches()) {
            _forgotState.update { it.copy(errorMessage = "Ingresa un correo electrónico válido") }
            return false
        }
        _forgotState.update { it.copy(messageSent = true) }
        return true
    }

    fun resetForgotState() {
        _forgotState.value = ForgotPasswordUiState()
    }

    fun resetLoginState() {
        _loginState.value = LoginUiState()
    }

    fun consumeLoginSuccess() {
        _loginState.update { it.copy(loginSuccess = false) }
    }

    fun consumeRegistrationSuccess() {
        _signUpState.update { it.copy(registrationSuccess = false) }
    }

    fun resetSignUpState() {
        _signUpState.value = SignUpUiState()
    }
}
