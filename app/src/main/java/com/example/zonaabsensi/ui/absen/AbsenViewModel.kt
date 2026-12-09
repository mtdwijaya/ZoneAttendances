package com.example.zonaabsensi.ui.absen

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.zonaabsensi.AbsenKuApp
import com.example.zonaabsensi.R
import com.example.zonaabsensi.config.MahasiswaCatalog
import com.example.zonaabsensi.data.local.AbsensiEntity
import com.example.zonaabsensi.data.repository.CheckInResult
import com.example.zonaabsensi.data.repository.CheckOutResult
import com.example.zonaabsensi.location.LocationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AbsenUiState(
    val mataKuliahOptions: List<String> = emptyList(),
    val selectedMataKuliah: String? = null,
    val kelas: String = "",
    val isLoadingLocation: Boolean = false,
    val isCheckingIn: Boolean = false,
    val isCheckingOut: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val jarakMeter: Float? = null,
    val dalamArea: Boolean = false,
    val locationError: LocationError? = null,
    val message: String? = null,
    val messageIsError: Boolean = false
)

enum class LocationError {
    PermissionDenied,
    GpsDisabled,
    Unavailable
}

class AbsenViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AbsenKuApp
    private val repository = app.absensiRepository
    private val locationHelper = app.locationHelper
    private val preferences = app.userPreferences

    private val _uiState = MutableStateFlow(AbsenUiState())
    val uiState: StateFlow<AbsenUiState> = _uiState.asStateFlow()

    val activeSession: StateFlow<AbsensiEntity?> = repository.observeActiveSession()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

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
                    val selected = state.selectedMataKuliah?.takeIf { it in krs }
                    state.copy(
                        mataKuliahOptions = krs,
                        selectedMataKuliah = selected,
                        kelas = profile.kelas.ifBlank { mahasiswa?.kelas.orEmpty() }
                    )
                }
            }
        }
    }

    fun selectMataKuliah(value: String) {
        _uiState.update { it.copy(selectedMataKuliah = value, message = null) }
    }

    fun refreshLocation() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoadingLocation = true, locationError = null, message = null)
            }
            when (val result = locationHelper.getCurrentLocation()) {
                is LocationResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoadingLocation = false,
                            latitude = result.latitude,
                            longitude = result.longitude,
                            jarakMeter = result.jarakMeter,
                            dalamArea = result.dalamArea,
                            locationError = null
                        )
                    }
                }
                LocationResult.PermissionDenied -> {
                    _uiState.update {
                        it.copy(
                            isLoadingLocation = false,
                            dalamArea = false,
                            jarakMeter = null,
                            locationError = LocationError.PermissionDenied
                        )
                    }
                }
                LocationResult.GpsDisabled -> {
                    _uiState.update {
                        it.copy(
                            isLoadingLocation = false,
                            dalamArea = false,
                            jarakMeter = null,
                            locationError = LocationError.GpsDisabled
                        )
                    }
                }
                LocationResult.Unavailable -> {
                    _uiState.update {
                        it.copy(
                            isLoadingLocation = false,
                            dalamArea = false,
                            jarakMeter = null,
                            locationError = LocationError.Unavailable
                        )
                    }
                }
            }
        }
    }

    fun checkIn() {
        val state = _uiState.value
        val mataKuliah = state.selectedMataKuliah ?: return
        val lat = state.latitude ?: return
        val lng = state.longitude ?: return
        val jarak = state.jarakMeter ?: return
        if (!state.dalamArea || state.isCheckingIn || state.isCheckingOut) return

        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingIn = true, message = null) }
            val result = repository.checkIn(mataKuliah, lat, lng, jarak)
            val (message, isError) = when (result) {
                CheckInResult.BerhasilTerkirim ->
                    getApplication<Application>().getString(R.string.check_in_berhasil) to false
                CheckInResult.TersimpanBelumTerkirim ->
                    getApplication<Application>().getString(R.string.check_in_tersimpan_gagal_kirim) to true
                CheckInResult.SudahAbsen ->
                    getApplication<Application>().getString(R.string.sudah_absen_hari_ini) to true
                CheckInResult.ProfilBelumLengkap ->
                    getApplication<Application>().getString(R.string.lengkapkan_profil) to true
                is CheckInResult.HarusCheckout ->
                    getApplication<Application>().getString(
                        R.string.harus_checkout_dulu,
                        result.mataKuliahAktif
                    ) to true
            }
            _uiState.update {
                it.copy(
                    isCheckingIn = false,
                    message = message,
                    messageIsError = isError
                )
            }
        }
    }

    fun checkOut() {
        val state = _uiState.value
        val lat = state.latitude ?: return
        val lng = state.longitude ?: return
        if (!state.dalamArea || state.isCheckingIn || state.isCheckingOut) return

        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingOut = true, message = null) }
            val result = repository.checkOut(lat, lng)
            val (message, isError) = when (result) {
                CheckOutResult.Berhasil ->
                    getApplication<Application>().getString(R.string.check_out_berhasil) to false
                CheckOutResult.TersimpanBelumTerkirim ->
                    getApplication<Application>().getString(R.string.check_out_tersimpan) to false
                CheckOutResult.TidakAdaSesi ->
                    getApplication<Application>().getString(R.string.tidak_ada_sesi) to true
                CheckOutResult.ProfilBelumLengkap ->
                    getApplication<Application>().getString(R.string.lengkapkan_profil) to true
            }
            _uiState.update {
                it.copy(
                    isCheckingOut = false,
                    message = message,
                    messageIsError = isError
                )
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
