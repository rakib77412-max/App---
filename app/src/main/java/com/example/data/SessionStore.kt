package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "khelo_freefire_session")

class SessionStore(private val context: Context) {
    private object Keys {
        val ID_TOKEN = stringPreferencesKey("id_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val UID = stringPreferencesKey("uid")
        val EMAIL = stringPreferencesKey("email")
        val REMEMBER_ME = booleanPreferencesKey("remember_me")
        val SAVED_EMAIL = stringPreferencesKey("saved_email")
    }

    suspend fun saveSession(session: AuthSession, rememberMe: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ID_TOKEN] = session.idToken
            prefs[Keys.REFRESH_TOKEN] = session.refreshToken
            prefs[Keys.UID] = session.uid
            prefs[Keys.EMAIL] = session.email
            prefs[Keys.REMEMBER_ME] = rememberMe
            if (rememberMe) {
                prefs[Keys.SAVED_EMAIL] = session.email
            }
        }
    }

    suspend fun loadSession(): AuthSession? {
        return context.dataStore.data.map { prefs ->
            val idToken = prefs[Keys.ID_TOKEN]
            val refreshToken = prefs[Keys.REFRESH_TOKEN]
            val uid = prefs[Keys.UID]
            val email = prefs[Keys.EMAIL]
            if (!idToken.isNullOrBlank() && !refreshToken.isNullOrBlank() && !uid.isNullOrBlank()) {
                AuthSession(
                    idToken = idToken,
                    refreshToken = refreshToken,
                    uid = uid,
                    email = email.orEmpty()
                )
            } else {
                null
            }
        }.first()
    }

    suspend fun loadRememberedEmail(): String {
        return context.dataStore.data.map { prefs ->
            if (prefs[Keys.REMEMBER_ME] == true) prefs[Keys.SAVED_EMAIL].orEmpty() else ""
        }.first()
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.ID_TOKEN)
            prefs.remove(Keys.REFRESH_TOKEN)
            prefs.remove(Keys.UID)
            prefs.remove(Keys.EMAIL)
        }
    }
}
