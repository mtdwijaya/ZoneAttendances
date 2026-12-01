package com.example.zonaabsensi.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

data class UserProfile(
    val nama: String = "",
    val nim: String = "",
    val darkMode: Boolean = false
)

class UserPreferences(private val context: Context) {
    private val namaKey = stringPreferencesKey("nama")
    private val nimKey = stringPreferencesKey("nim")
    private val darkModeKey = booleanPreferencesKey("dark_mode")

    val profile: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        UserProfile(
            nama = prefs[namaKey].orEmpty(),
            nim = prefs[nimKey].orEmpty(),
            darkMode = prefs[darkModeKey] ?: false
        )
    }

    suspend fun saveProfile(nama: String, nim: String) {
        context.dataStore.edit { prefs ->
            prefs[namaKey] = nama.trim()
            prefs[nimKey] = nim.trim()
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[darkModeKey] = enabled
        }
    }
}
