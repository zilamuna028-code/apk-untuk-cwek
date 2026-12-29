package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AuthSession
import kotlinx.coroutines.flow.firstOrNull

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "period_diary_session")

class SessionStorage(private val context: Context) {

    private object Keys {
        val USER_ID = stringPreferencesKey("user_id")
        val EMAIL = stringPreferencesKey("email")
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val EXPIRES_AT = longPreferencesKey("expires_at")
    }

    suspend fun saveSession(session: AuthSession) {
        context.authDataStore.edit { prefs ->
            prefs[Keys.USER_ID] = session.userId
            prefs[Keys.EMAIL] = session.email
            prefs[Keys.ACCESS_TOKEN] = session.accessToken
            prefs[Keys.REFRESH_TOKEN] = session.refreshToken
            prefs[Keys.EXPIRES_AT] = session.expiresAtEpochSeconds
        }
    }

    suspend fun readSession(): AuthSession? {
        val prefs = context.authDataStore.data.firstOrNull() ?: return null
        val userId = prefs[Keys.USER_ID].orEmpty()
        val email = prefs[Keys.EMAIL].orEmpty()
        val accessToken = prefs[Keys.ACCESS_TOKEN].orEmpty()
        val refreshToken = prefs[Keys.REFRESH_TOKEN].orEmpty()
        val expiresAt = prefs[Keys.EXPIRES_AT] ?: 0L
        if (userId.isBlank() || accessToken.isBlank() || refreshToken.isBlank()) {
            return null
        }
        return AuthSession(
            userId = userId,
            email = email,
            accessToken = accessToken,
            refreshToken = refreshToken,
            expiresAtEpochSeconds = expiresAt
        )
    }

    suspend fun clearSession() {
        context.authDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
