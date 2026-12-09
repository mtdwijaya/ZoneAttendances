package com.example.zonaabsensi.ui.izin

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.zonaabsensi.AbsenKuApp
import com.example.zonaabsensi.R
import com.example.zonaabsensi.config.MahasiswaCatalog
import com.example.zonaabsensi.data.local.JenisIzin
import com.example.zonaabsensi.data.repository.AjukanIzinResult
import com.example.zonaabsensi.util.AppImageStore
import com.example.zonaabsensi.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class IzinUiState(
    val mataKuliahOptions: List<String> = emptyList(),
    val selectedMataKuliah: String? = null,
    val jenis: JenisIzin = JenisIzin.IZIN,
    val tanggalMillis: Long = DateUtils.startOfTodayUtc(),
    val alasan: String = "",
    val buktiUri: Uri? = null,
    val buktiPath: String? = null,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val success: Boolean = false
)

class IzinViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AbsenKuApp
    private val repository = app.absensiRepository
    private val preferences = app.userPreferences

    private val _uiState = MutableStateFlow(IzinUiState())
    val uiState: StateFlow<IzinUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferences.ensureKelasSynced()
            preferences.profile.collect { profile ->
                val mahasiswa = MahasiswaCatalog.findByNim(profile.nim)
                    ?: MahasiswaCatalog.mahasiswa.firstOrNull {
                        it.nama.equals(profile.nama, ignoreCase = true)
                    }
                val krs = mahasiswa?.krs.orEmpty()
                _uiState.update { state ->
                    state.copy(
                        mataKuliahOptions = krs,
                        selectedMataKuliah = state.selectedMataKuliah?.takeIf { it in krs }
                    )
                }
            }
        }
    }

    fun selectMataKuliah(value: String) {
        _uiState.update { it.copy(selectedMataKuliah = value, errorMessage = null) }
    }

    fun setJenis(jenis: JenisIzin) {
        _uiState.update { it.copy(jenis = jenis, errorMessage = null) }
    }

    fun setTanggal(millis: Long) {
        if (!DateUtils.isOnOrAfterToday(millis)) {
            _uiState.update {
                it.copy(
                    errorMessage = getApplication<Application>().getString(R.string.tanggal_tidak_boleh_mundur)
                )
            }
            return
        }
        _uiState.update { it.copy(tanggalMillis = millis, errorMessage = null) }
    }

    fun onAlasanChange(value: String) {
        _uiState.update { it.copy(alasan = value, errorMessage = null) }
    }

    fun setBukti(uri: Uri?) {
        if (uri == null) {
            _uiState.update { it.copy(buktiUri = null, buktiPath = null) }
            return
        }
        val path = AppImageStore.copyToInternal(getApplication(), uri, folder = "bukti_izin")
        _uiState.update {
            it.copy(
                buktiUri = uri,
                buktiPath = path,
                errorMessage = if (path == null) {
                    getApplication<Application>().getString(R.string.bukti_gagal_disimpan)
                } else {
                    null
                }
            )
        }
    }

    fun clearBukti() {
        _uiState.update { it.copy(buktiUri = null, buktiPath = null) }
    }

    fun submit() {
        val state = _uiState.value
        val mk = state.selectedMataKuliah
        if (mk.isNullOrBlank() || state.alasan.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = getApplication<Application>().getString(R.string.izin_wajib_isi))
            }
            return
        }
        if (!DateUtils.isOnOrAfterToday(state.tanggalMillis)) {
            _uiState.update {
                it.copy(
                    errorMessage = getApplication<Application>().getString(R.string.tanggal_tidak_boleh_mundur)
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = repository.ajukanIzin(
                mataKuliah = mk,
                jenis = state.jenis,
                tanggalMillis = state.tanggalMillis,
                alasan = state.alasan,
                buktiUri = state.buktiPath
            )
            val error = when (result) {
                AjukanIzinResult.Berhasil -> null
                AjukanIzinResult.ProfilBelumLengkap ->
                    getApplication<Application>().getString(R.string.lengkapkan_profil)
                AjukanIzinResult.DataTidakLengkap ->
                    getApplication<Application>().getString(R.string.izin_wajib_isi)
                AjukanIzinResult.SudahCheckIn ->
                    getApplication<Application>().getString(R.string.izin_sudah_check_in)
                AjukanIzinResult.SudahAdaPengajuan ->
                    getApplication<Application>().getString(R.string.izin_sudah_ada)
            }
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    errorMessage = error,
                    success = result == AjukanIzinResult.Berhasil
                )
            }
        }
    }
}
