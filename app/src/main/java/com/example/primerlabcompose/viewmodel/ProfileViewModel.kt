package com.example.primerlabcompose.viewmodel

import androidx.lifecycle.ViewModel
import com.example.primerlabcompose.data.local.preferences.AuthPreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ProfileUiState(
    val fullName: String = "",
    val email: String = "",
    val twoFactorEnabled: Boolean = true,
    val pushNotificationsEnabled: Boolean = true,
    val darkModeEnabled: Boolean = false,
    val saveSuccess: Boolean = false
)

class ProfileViewModel(
    private val authPreferencesManager: AuthPreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        _uiState.update {
            it.copy(
                fullName = authPreferencesManager.getUserName(),
                email    = authPreferencesManager.getUserEmail()
            )
        }
    }

    fun onFullNameChanged(value: String) {
        _uiState.update { it.copy(fullName = value, saveSuccess = false) }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, saveSuccess = false) }
    }

    fun onTwoFactorToggle() {
        _uiState.update { it.copy(twoFactorEnabled = !it.twoFactorEnabled) }
    }

    fun onPushNotificationsToggle() {
        _uiState.update { it.copy(pushNotificationsEnabled = !it.pushNotificationsEnabled) }
    }

    fun onDarkModeToggle() {
        _uiState.update { it.copy(darkModeEnabled = !it.darkModeEnabled) }
    }

    fun saveChanges() {
        val s = _uiState.value
        authPreferencesManager.saveSession(name = s.fullName, email = s.email)
        _uiState.update { it.copy(saveSuccess = true) }
    }

    fun logOut() {
        authPreferencesManager.clearSession()
    }
}
