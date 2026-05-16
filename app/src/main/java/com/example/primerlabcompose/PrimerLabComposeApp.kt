package com.example.primerlabcompose

import android.app.Application
import com.example.primerlabcompose.data.local.database.DatabaseProvider
import com.example.primerlabcompose.data.local.preferences.AuthPreferencesManager
import com.example.primerlabcompose.data.local.preferences.CalendarPreferencesManager
import com.example.primerlabcompose.data.repository.TasksRepository
import com.example.primerlabcompose.viewmodel.AppViewModelFactory
import dagger.hilt.android.HiltAndroidApp

/**
 * Application que centraliza las dependencias compartidas.
 */
@HiltAndroidApp
class PrimerLabComposeApp : Application() {

    private val database by lazy { DatabaseProvider.getDatabase(this) }
    private val taskDao by lazy { database.taskDao() }
    private val calendarPreferencesManager by lazy { CalendarPreferencesManager(this) }
    private val authPreferencesManager by lazy { AuthPreferencesManager(this) }
    private val tasksRepository by lazy { TasksRepository(taskDao) }

    val appViewModelFactory by lazy {
        AppViewModelFactory(
            tasksRepository = tasksRepository,
            calendarPreferencesManager = calendarPreferencesManager,
            authPreferencesManager = authPreferencesManager
        )
    }
}
