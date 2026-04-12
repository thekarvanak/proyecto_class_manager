package com.example.primerlabcompose.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.primerlabcompose.data.local.preferences.AuthPreferencesManager
import com.example.primerlabcompose.data.local.preferences.CalendarPreferencesManager
import com.example.primerlabcompose.data.repository.TasksRepository

/**
 * Factory manual para inyectar Room + SharedPreferences en los ViewModel.
 */
class AppViewModelFactory(
    private val tasksRepository: TasksRepository,
    private val calendarPreferencesManager: CalendarPreferencesManager,
    private val authPreferencesManager: AuthPreferencesManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(tasksRepository, authPreferencesManager) as T
            }
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(authPreferencesManager) as T
            }
            modelClass.isAssignableFrom(CalendarViewModel::class.java) -> {
                CalendarViewModel(tasksRepository, calendarPreferencesManager) as T
            }
            modelClass.isAssignableFrom(TaskDetailsViewModel::class.java) -> {
                TaskDetailsViewModel(tasksRepository) as T
            }
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                ProfileViewModel(authPreferencesManager) as T
            }
            modelClass.isAssignableFrom(AboutUsViewModel::class.java) -> {
                AboutUsViewModel() as T
            }
            else -> throw IllegalArgumentException("ViewModel no soportado: ${modelClass.name}")
        }
    }
}

