package com.example.zonaabsensi.ui.profil

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.zonaabsensi.AbsenKuApp
import com.example.zonaabsensi.R
import com.example.zonaabsensi.data.prefs.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfilUiState(
    val namaInput: String = "",
    val nimInput: String = "",
    val hydrated: Boolean = false,
    val message: String? = null
)

class ProfilViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = (application as AbsenKuApp).userPreferences

    val profile: StateFlow<UserProfile> = preferences.profile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserProfile())

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferences.profile.collect { saved ->
                _uiState.update { current ->
                    if (!current.hydrated) {
                        current.copy(
                            namaInput = saved.nama,
                            nimInput = saved.nim,
                            hydrated = true
                        )
                    } else {
                        current
                    }
                }
            }
        }
    }

    fun onNamaChange(value: String) {
        _uiState.update { it.copy(namaInput = value, message = null) }
    }

    fun onNimChange(value: String) {
        _uiState.update { it.copy(nimInput = value, message = null) }
    }

    fun saveProfile() {
        viewModelScope.launch {
            val state = _uiState.value
            preferences.saveProfile(state.namaInput, state.nimInput)
            _uiState.update {
                it.copy(message = getApplication<Application>().getString(R.string.profil_tersimpan))
            }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setDarkMode(enabled)
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
