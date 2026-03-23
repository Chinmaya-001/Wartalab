package com.mobidev.wartalab.manager

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

val Context.dataStore by preferencesDataStore(name = "auth_prefs")

class TokenManager(private val context: Context) {

    companion object {
        val TOKEN_KEY = stringPreferencesKey("jwt_token")

        val FCMToken_KEY = stringPreferencesKey("fcm_token")
        val USER_ID_KEY = longPreferencesKey("user_id")
    }

    suspend fun saveToken(token: String) {
        android.util.Log.d("TOKEN_MANAGER", "Saving token to DataStore")
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
        }
    }

    suspend fun saveFcmToken(token: String){
        Log.d("TOKEN_MANAGER", "Saving token to DataStore")
        context.dataStore.edit { prefs ->
            prefs[FCMToken_KEY] = token
        }
    }

    suspend fun saveAuthData(token: String, userId: Long) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
            prefs[USER_ID_KEY] = userId
        }
    }

    suspend fun getUserId(): Long? {
        val prefs = context.dataStore.data.first()
        return prefs[USER_ID_KEY]
    }

    suspend fun getToken(): String? {
        val prefs = context.dataStore.data.first()
        val token = prefs[TOKEN_KEY]
        android.util.Log.d("TOKEN_MANAGER", "Retrieved token from DataStore: ${if (token != null) "FOUND" else "NULL"}")
        return token
    }

    suspend fun getFcmToken(): String? {
        val prefs = context.dataStore.data.first()
        Log.d("TOKEN_MANAGER", "Retrieved fcmToken from DataStore: ${prefs[FCMToken_KEY]}")
        return prefs[FCMToken_KEY]

    }

    suspend fun clearAuthData() {
        context.dataStore.edit { prefs ->
            prefs.remove(TOKEN_KEY)
            prefs.remove(USER_ID_KEY)
        }
    }
}