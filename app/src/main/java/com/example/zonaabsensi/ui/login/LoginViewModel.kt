package com.example.zonaabsensi.ui.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.zonaabsensi.AbsenKuApp
import com.example.zonaabsensi.R
import com.example.zonaabsensi.config.AuthConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val nama: String = "",
    val nim: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = (application as AbsenKuApp).userPreferences

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onNamaChange(value: String) {
        _uiState.update { it.copy(nama = value, errorMessage = null) }
    }

    fun onNimChange(value: String) {
        _uiState.update { it.copy(nim = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun login(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.nama.isBlank() || state.nim.isBlank() || state.password.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = getApplication<Application>().getString(R.string.login_wajib_isi))
            }
            return
        }
        val mahasiswa = AuthConfig.resolve(state.nama, state.nim, state.password)
        if (mahasiswa == null) {
            _uiState.update {
                it.copy(errorMessage = getApplication<Application>().getString(R.string.login_gagal))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            preferences.login(mahasiswa.nama, mahasiswa.nim, mahasiswa.kelas)
            _uiState.update { it.copy(isLoading = false) }
            onSuccess()
        }
    }
}
