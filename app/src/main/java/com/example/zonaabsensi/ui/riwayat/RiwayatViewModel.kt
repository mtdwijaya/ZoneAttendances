package com.example.zonaabsensi.ui.riwayat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.zonaabsensi.AbsenKuApp
import com.example.zonaabsensi.R
import com.example.zonaabsensi.data.local.AbsensiEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RiwayatUiState(
    val isRetryingId: Long? = null,
    val message: String? = null,
    val messageIsError: Boolean = false
)

class RiwayatViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as AbsenKuApp).absensiRepository

    val absensiList: StateFlow<List<AbsensiEntity>> = repository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _uiState = MutableStateFlow(RiwayatUiState())
    val uiState: StateFlow<RiwayatUiState> = _uiState.asStateFlow()

    fun kirimUlang(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRetryingId = id, message = null) }
            val ok = repository.kirimUlang(id)
            _uiState.update {
                it.copy(
                    isRetryingId = null,
                    message = getApplication<Application>().getString(
                        if (ok) R.string.kirim_ulang_berhasil else R.string.kirim_ulang_gagal
                    ),
                    messageIsError = !ok
                )
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
