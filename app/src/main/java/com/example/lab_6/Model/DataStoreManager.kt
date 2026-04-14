package com.example.lab_6.Model

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

object PreferencesKeys {
    val USER_NAME = stringPreferencesKey("user_name")
    val SORT_MODE = stringPreferencesKey("sort_mode")
    val DARK_MODE = booleanPreferencesKey("dark_mode")
}

class DataStoreManager(private val context: Context) {

    val userNameFlow: Flow<String> = context.dataStore.data
        .map { it[PreferencesKeys.USER_NAME] ?: "" }

    val sortModeFlow: Flow<String> = context.dataStore.data
        .map { it[PreferencesKeys.SORT_MODE] ?: "Всі" }

    val darkModeFlow: Flow<Boolean> = context.dataStore.data
        .map { it[PreferencesKeys.DARK_MODE] ?: false }

    suspend fun saveUserName(name: String) {
        context.dataStore.edit {
            it[PreferencesKeys.USER_NAME] = name
        }
    }

    suspend fun saveSortMode(mode: String) {
        context.dataStore.edit {
            it[PreferencesKeys.SORT_MODE] = mode
        }
    }

    suspend fun saveDarkMode(enabled: Boolean) {
        context.dataStore.edit {
            it[PreferencesKeys.DARK_MODE] = enabled
        }
    }
}