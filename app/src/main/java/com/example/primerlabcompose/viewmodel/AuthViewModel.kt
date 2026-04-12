package com.example.primerlabcompose.viewmodel

import androidx.lifecycle.ViewModel
import com.example.primerlabcompose.data.local.preferences.AuthPreferencesManager
import com.example.primerlabcompose.data.model.ForgotPasswordUiState
import com.example.primerlabcompose.data.model.LoginUiState
import com.example.primerlabcompose.data.model.SignUpUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AuthViewModel(
    private val authPreferencesManager: AuthPreferencesManager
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

    fun onLogin(): Boolean {
        val state = _loginState.value
        if (state.email.isBlank()) {
            _loginState.update { it.copy(errorMessage = "El correo electrónico es obligatorio") }
            return false
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(state.email).matches()) {
            _loginState.update { it.copy(errorMessage = "Ingresa un correo electrónico válido") }
            return false
        }
        if (state.password.length < 6) {
            _loginState.update { it.copy(errorMessage = "La contraseña debe tener al menos 6 caracteres") }
            return false
        }
        // Preserva el nombre registrado; solo actualiza si no existe uno previo
        val existingName = authPreferencesManager.getUserName()
        val nameToSave = if (existingName.isBlank()) state.email.substringBefore("@") else existingName
        authPreferencesManager.saveSession(name = nameToSave, email = state.email)
        return true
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

    fun onSignUp(): Boolean {
        val s = _signUpState.value
        if (s.name.isBlank()) {
            _signUpState.update { it.copy(errorMessage = "El nombre es obligatorio") }
            return false
        }
        if (s.lastName.isBlank()) {
            _signUpState.update { it.copy(errorMessage = "El apellido es obligatorio") }
            return false
        }
        if (s.email.isBlank()) {
            _signUpState.update { it.copy(errorMessage = "El correo electrónico es obligatorio") }
            return false
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(s.email).matches()) {
            _signUpState.update { it.copy(errorMessage = "Ingresa un correo electrónico válido") }
            return false
        }
        if (s.password.length < 6) {
            _signUpState.update { it.copy(errorMessage = "La contraseña debe tener al menos 6 caracteres") }
            return false
        }
        if (s.password != s.confirmPassword) {
            _signUpState.update { it.copy(errorMessage = "Las contraseñas no coinciden") }
            return false
        }
        authPreferencesManager.saveSession(name = "${s.name} ${s.lastName}", email = s.email)
        _signUpState.update { it.copy(registrationSuccess = true) }
        return true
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

    fun resetSignUpState() {
        _signUpState.value = SignUpUiState()
    }
}
