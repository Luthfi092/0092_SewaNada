package com.example.sewanada.data.local

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.sewanada.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("session")

sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val userId: Int, val role: String, val name: String) : SessionState
}

class TokenStorage(private val context: Context) {
    private val ACCESS = stringPreferencesKey("access")
    private val REFRESH = stringPreferencesKey("refresh")
    private val USER_ID = intPreferencesKey("user_id")
    private val ROLE = stringPreferencesKey("role")
    private val NAME = stringPreferencesKey("name")

    val accessToken: Flow<String?> = context.dataStore.data.map { it[ACCESS] }
    val refreshToken: Flow<String?> = context.dataStore.data.map { it[REFRESH] }

    val session: Flow<SessionState> = context.dataStore.data.map { p ->
        if (p[ACCESS] == null) SessionState.LoggedOut
        else SessionState.LoggedIn(p[USER_ID] ?: 0, p[ROLE] ?: "renter", p[NAME] ?: "")
    }

    suspend fun save(access: String, refresh: String, user: User) {
        context.dataStore.edit {
            it[ACCESS] = access; it[REFRESH] = refresh
            it[USER_ID] = user.id; it[ROLE] = user.role; it[NAME] = user.name
        }
    }

    suspend fun saveTokens(access: String, refresh: String) {
        context.dataStore.edit { it[ACCESS] = access; it[REFRESH] = refresh }
    }

    suspend fun updateName(name: String) {
        context.dataStore.edit { it[NAME] = name }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
