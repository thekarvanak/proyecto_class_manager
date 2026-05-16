package com.example.primerlabcompose.data.local.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val TOKEN_DATASTORE_NAME = "token_datastore"
private val Context.tokenDataStore by preferencesDataStore(name = TOKEN_DATASTORE_NAME)

@Singleton
class TokenDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val jwtKey = stringPreferencesKey("jwt_token")

    val tokenFlow: Flow<String?> = context.tokenDataStore.data
        .map { preferences: Preferences -> preferences[jwtKey] }

    suspend fun saveToken(token: String) {
        context.tokenDataStore.edit { prefs -> prefs[jwtKey] = token }
    }

    suspend fun clearToken() {
        context.tokenDataStore.edit { prefs -> prefs.remove(jwtKey) }
    }

    suspend fun fetchToken(): String? = tokenFlow.first()
}

