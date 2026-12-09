package com.example.zonaabsensi.ui.profil

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.zonaabsensi.AbsenKuApp
import com.example.zonaabsensi.config.MahasiswaCatalog
import com.example.zonaabsensi.data.prefs.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfilUiState(
    val isEditing: Boolean = false,
    val editNama: String = "",
    val editNim: String = "",
    val errorMessage: String? = null,
    val savedMessage: String? = null
)

class ProfilViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = (application as AbsenKuApp).userPreferences

    val profile: StateFlow<UserProfile> = preferences.profile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserProfile())

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setDarkMode(enabled)
        }
    }

    fun startEdit(nama: String, nim: String) {
        _uiState.update {
            it.copy(
                isEditing = true,
                editNama = nama,
                editNim = nim,
                errorMessage = null,
                savedMessage = null
            )
        }
    }

    fun cancelEdit() {
        _uiState.update {
            it.copy(
                isEditing = false,
                errorMessage = null
            )
        }
    }

    fun onEditNamaChange(value: String) {
        _uiState.update { it.copy(editNama = value, errorMessage = null) }
    }

    fun onEditNimChange(value: String) {
        _uiState.update { it.copy(editNim = value, errorMessage = null) }
    }

    fun saveProfile() {
        val nama = _uiState.value.editNama.trim()
        val nim = _uiState.value.editNim.trim()
        if (nama.isBlank() || nim.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama dan NIM wajib diisi.") }
            return
        }
        val fromCatalog = MahasiswaCatalog.findByNim(nim)
        val kelas = fromCatalog?.kelas ?: profile.value.kelas
        viewModelScope.launch {
            preferences.updateProfile(nama, nim, kelas)
            _uiState.update {
                it.copy(
                    isEditing = false,
                    errorMessage = null,
                    savedMessage = "saved"
                )
            }
        }
    }

    fun clearSavedMessage() {
        _uiState.update { it.copy(savedMessage = null) }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            preferences.logout()
            onLoggedOut()
        }
    }
}
