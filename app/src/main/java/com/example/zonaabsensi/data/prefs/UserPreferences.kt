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
    val kelas: String = "",
    val darkMode: Boolean = false,
    val isLoggedIn: Boolean = false
)

class UserPreferences(private val context: Context) {
    private val namaKey = stringPreferencesKey("nama")
    private val nimKey = stringPreferencesKey("nim")
    private val kelasKey = stringPreferencesKey("kelas")
    private val darkModeKey = booleanPreferencesKey("dark_mode")
    private val loggedInKey = booleanPreferencesKey("is_logged_in")

    val profile: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        UserProfile(
            nama = prefs[namaKey].orEmpty(),
            nim = prefs[nimKey].orEmpty(),
            kelas = prefs[kelasKey].orEmpty(),
            darkMode = prefs[darkModeKey] ?: false,
            isLoggedIn = prefs[loggedInKey] ?: false
        )
    }

    suspend fun login(nama: String, nim: String, kelas: String) {
        context.dataStore.edit { prefs ->
            prefs[namaKey] = nama.trim()
            prefs[nimKey] = nim.trim()
            prefs[kelasKey] = kelas.trim()
            prefs[loggedInKey] = true
        }
    }

    suspend fun updateProfile(nama: String, nim: String, kelas: String) {
        context.dataStore.edit { prefs ->
            prefs[namaKey] = nama.trim()
            prefs[nimKey] = nim.trim()
            prefs[kelasKey] = kelas.trim()
        }
    }

    suspend fun logout() {
        context.dataStore.edit { prefs ->
            prefs.remove(namaKey)
            prefs.remove(nimKey)
            prefs.remove(kelasKey)
            prefs[loggedInKey] = false
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[darkModeKey] = enabled
        }
    }
}
