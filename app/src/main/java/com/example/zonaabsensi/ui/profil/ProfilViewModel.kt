package com.example.zonaabsensi.ui.profil

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.zonaabsensi.AbsenKuApp
import com.example.zonaabsensi.R
import com.example.zonaabsensi.config.MahasiswaCatalog
import com.example.zonaabsensi.data.prefs.UserProfile
import com.example.zonaabsensi.util.AppImageStore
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
    val pendingFotoPath: String? = null,
    val errorMessage: String? = null,
    val savedMessage: String? = null
)

class ProfilViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = (application as AbsenKuApp).userPreferences

    val profile: StateFlow<UserProfile> = preferences.profile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserProfile())

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferences.ensureKelasSynced()
        }
    }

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
                pendingFotoPath = null,
                errorMessage = null,
                savedMessage = null
            )
        }
    }

    fun cancelEdit() {
        _uiState.update {
            it.copy(
                isEditing = false,
                pendingFotoPath = null,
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

    fun setFoto(uri: Uri?) {
        if (uri == null) return
        val path = AppImageStore.copyToInternal(
            getApplication(),
            uri,
            folder = "profil"
        )
        if (path == null) {
            _uiState.update {
                it.copy(
                    errorMessage = getApplication<Application>().getString(R.string.bukti_gagal_disimpan)
                )
            }
            return
        }
        if (_uiState.value.isEditing) {
            _uiState.update { it.copy(pendingFotoPath = path, errorMessage = null) }
        } else {
            viewModelScope.launch {
                preferences.updateFotoPath(path)
                _uiState.update {
                    it.copy(savedMessage = "saved", errorMessage = null)
                }
            }
        }
    }

    fun hapusFoto() {
        if (_uiState.value.isEditing) {
            _uiState.update { it.copy(pendingFotoPath = "") }
        } else {
            viewModelScope.launch {
                preferences.updateFotoPath(null)
            }
        }
    }

    fun saveProfile() {
        val nama = _uiState.value.editNama.trim()
        val nim = _uiState.value.editNim.trim()
        if (nama.isBlank() || nim.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama dan NIM wajib diisi.") }
            return
        }
        val fromCatalog = MahasiswaCatalog.findByNim(nim)
            ?: MahasiswaCatalog.mahasiswa.firstOrNull { it.nama.equals(nama, ignoreCase = true) }
        val kelas = fromCatalog?.kelas ?: profile.value.kelas
        val pendingFoto = _uiState.value.pendingFotoPath
        viewModelScope.launch {
            preferences.updateProfile(nama, nim, kelas)
            when {
                pendingFoto == "" -> preferences.updateFotoPath(null)
                !pendingFoto.isNullOrBlank() -> preferences.updateFotoPath(pendingFoto)
            }
            _uiState.update {
                it.copy(
                    isEditing = false,
                    pendingFotoPath = null,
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
