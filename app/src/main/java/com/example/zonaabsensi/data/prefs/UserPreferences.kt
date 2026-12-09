package com.example.zonaabsensi.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.zonaabsensi.config.MahasiswaCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

data class UserProfile(
    val nama: String = "",
    val nim: String = "",
    val kelas: String = "",
    val fotoPath: String = "",
    val darkMode: Boolean = false,
    val isLoggedIn: Boolean = false
)

class UserPreferences(private val context: Context) {
    private val namaKey = stringPreferencesKey("nama")
    private val nimKey = stringPreferencesKey("nim")
    private val kelasKey = stringPreferencesKey("kelas")
    private val fotoPathKey = stringPreferencesKey("foto_path")
    private val darkModeKey = booleanPreferencesKey("dark_mode")
    private val loggedInKey = booleanPreferencesKey("is_logged_in")

    val profile: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        val nim = prefs[nimKey].orEmpty()
        val storedKelas = prefs[kelasKey].orEmpty()
        val kelas = storedKelas.ifBlank {
            MahasiswaCatalog.findByNim(nim)?.kelas.orEmpty()
        }
        UserProfile(
            nama = prefs[namaKey].orEmpty(),
            nim = nim,
            kelas = kelas,
            fotoPath = prefs[fotoPathKey].orEmpty(),
            darkMode = prefs[darkModeKey] ?: false,
            isLoggedIn = prefs[loggedInKey] ?: false
        )
    }

    suspend fun login(nama: String, nim: String, kelas: String) {
        val resolvedKelas = kelas.ifBlank {
            MahasiswaCatalog.findByNim(nim)?.kelas.orEmpty()
        }
        context.dataStore.edit { prefs ->
            prefs[namaKey] = nama.trim()
            prefs[nimKey] = nim.trim()
            prefs[kelasKey] = resolvedKelas.trim()
            prefs[loggedInKey] = true
        }
    }

    suspend fun ensureKelasSynced() {
        context.dataStore.edit { prefs ->
            val nim = prefs[nimKey].orEmpty()
            if (nim.isBlank()) return@edit
            if (prefs[kelasKey].orEmpty().isNotBlank()) return@edit
            val kelas = MahasiswaCatalog.findByNim(nim)?.kelas.orEmpty()
            if (kelas.isNotBlank()) {
                prefs[kelasKey] = kelas
            }
        }
    }

    suspend fun updateProfile(nama: String, nim: String, kelas: String) {
        val resolvedKelas = kelas.ifBlank {
            MahasiswaCatalog.findByNim(nim)?.kelas.orEmpty()
        }
        context.dataStore.edit { prefs ->
            prefs[namaKey] = nama.trim()
            prefs[nimKey] = nim.trim()
            prefs[kelasKey] = resolvedKelas.trim()
        }
    }

    suspend fun updateFotoPath(path: String?) {
        context.dataStore.edit { prefs ->
            if (path.isNullOrBlank()) {
                prefs.remove(fotoPathKey)
            } else {
                prefs[fotoPathKey] = path
            }
        }
    }

    suspend fun logout() {
        context.dataStore.edit { prefs ->
            prefs.remove(namaKey)
            prefs.remove(nimKey)
            prefs.remove(kelasKey)
            prefs.remove(fotoPathKey)
            prefs[loggedInKey] = false
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[darkModeKey] = enabled
        }
    }
}
