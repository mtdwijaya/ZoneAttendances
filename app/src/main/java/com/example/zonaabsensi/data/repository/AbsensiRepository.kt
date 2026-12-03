package com.example.zonaabsensi.data.repository

import com.example.zonaabsensi.data.local.AbsensiDao
import com.example.zonaabsensi.data.local.AbsensiEntity
import com.example.zonaabsensi.data.prefs.UserPreferences
import com.example.zonaabsensi.data.remote.AbsensiApi
import com.example.zonaabsensi.data.remote.AbsensiRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.Calendar

class AbsensiRepository(
    private val dao: AbsensiDao,
    private val api: AbsensiApi,
    private val userPreferences: UserPreferences
) {
    fun observeAll(): Flow<List<AbsensiEntity>> = dao.observeAll()

    fun observeById(id: Long): Flow<AbsensiEntity?> = dao.observeById(id)

    fun observeActiveSession(): Flow<AbsensiEntity?> = dao.observeActiveSession()

    suspend fun getActiveSession(): AbsensiEntity? = dao.getActiveSession()

    suspend fun sudahAbsenHariIni(mataKuliah: String, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val (start, end) = dayBounds(nowMillis)
        return dao.countForCourseOnDay(mataKuliah, start, end) > 0
    }

    suspend fun checkIn(
        mataKuliah: String,
        latitude: Double,
        longitude: Double,
        jarak: Float
    ): CheckInResult {
        val profile = userPreferences.profile.first()
        if (!profile.isLoggedIn || profile.nama.isBlank() || profile.nim.isBlank()) {
            return CheckInResult.ProfilBelumLengkap
        }

        val active = dao.getActiveSession()
        if (active != null) {
            return CheckInResult.HarusCheckout(active.mataKuliah)
        }

        if (sudahAbsenHariIni(mataKuliah)) {
            return CheckInResult.SudahAbsen
        }

        val entity = AbsensiEntity(
            mataKuliah = mataKuliah,
            waktu = System.currentTimeMillis(),
            latitude = latitude,
            longitude = longitude,
            jarak = jarak,
            terkirim = false
        )
        val id = dao.insert(entity)
        val saved = entity.copy(id = id)
        val terkirim = kirimKeServer(saved, profile.nama, profile.nim, aksi = "check_in")
        if (terkirim) {
            dao.update(saved.copy(terkirim = true))
            return CheckInResult.BerhasilTerkirim
        }
        return CheckInResult.TersimpanBelumTerkirim
    }

    suspend fun checkOut(
        latitude: Double,
        longitude: Double
    ): CheckOutResult {
        val profile = userPreferences.profile.first()
        if (!profile.isLoggedIn || profile.nama.isBlank() || profile.nim.isBlank()) {
            return CheckOutResult.ProfilBelumLengkap
        }

        val active = dao.getActiveSession() ?: return CheckOutResult.TidakAdaSesi

        val updated = active.copy(
            checkOutWaktu = System.currentTimeMillis(),
            checkOutLatitude = latitude,
            checkOutLongitude = longitude
        )
        dao.update(updated)
        val terkirim = kirimKeServer(updated, profile.nama, profile.nim, aksi = "check_out")
        if (terkirim && !updated.terkirim) {
            dao.update(updated.copy(terkirim = true))
        }
        return if (terkirim) {
            CheckOutResult.Berhasil
        } else {
            CheckOutResult.TersimpanBelumTerkirim
        }
    }

    suspend fun kirimUlang(id: Long): Boolean {
        val entity = dao.getById(id) ?: return false
        if (entity.terkirim) return true
        val profile = userPreferences.profile.first()
        val ok = kirimKeServer(entity, profile.nama, profile.nim, aksi = "check_in")
        if (ok) {
            dao.update(entity.copy(terkirim = true))
        }
        return ok
    }

    private suspend fun kirimKeServer(
        entity: AbsensiEntity,
        nama: String,
        nim: String,
        aksi: String
    ): Boolean {
        return try {
            val response = api.kirimAbsensi(
                AbsensiRequest(
                    nama = nama,
                    nim = nim,
                    mataKuliah = "${entity.mataKuliah} ($aksi)",
                    waktu = entity.checkOutWaktu ?: entity.waktu,
                    latitude = entity.checkOutLatitude ?: entity.latitude,
                    longitude = entity.checkOutLongitude ?: entity.longitude,
                    jarak = entity.jarak
                )
            )
            response.isSuccessful
        } catch (_: Exception) {
            false
        }
    }

    private fun dayBounds(nowMillis: Long): Pair<Long, Long> {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_YEAR, 1)
        return start to cal.timeInMillis
    }
}

sealed interface CheckInResult {
    data object BerhasilTerkirim : CheckInResult
    data object TersimpanBelumTerkirim : CheckInResult
    data object SudahAbsen : CheckInResult
    data object ProfilBelumLengkap : CheckInResult
    data class HarusCheckout(val mataKuliahAktif: String) : CheckInResult
}

sealed interface CheckOutResult {
    data object Berhasil : CheckOutResult
    data object TersimpanBelumTerkirim : CheckOutResult
    data object TidakAdaSesi : CheckOutResult
    data object ProfilBelumLengkap : CheckOutResult
}
