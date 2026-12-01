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
        if (profile.nama.isBlank() || profile.nim.isBlank()) {
            return CheckInResult.ProfilBelumLengkap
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
        val terkirim = kirimKeServer(saved, profile.nama, profile.nim)
        if (terkirim) {
            dao.update(saved.copy(terkirim = true))
            return CheckInResult.BerhasilTerkirim
        }
        return CheckInResult.TersimpanBelumTerkirim
    }

    suspend fun kirimUlang(id: Long): Boolean {
        val entity = dao.getById(id) ?: return false
        if (entity.terkirim) return true
        val profile = userPreferences.profile.first()
        val ok = kirimKeServer(entity, profile.nama, profile.nim)
        if (ok) {
            dao.update(entity.copy(terkirim = true))
        }
        return ok
    }

    private suspend fun kirimKeServer(
        entity: AbsensiEntity,
        nama: String,
        nim: String
    ): Boolean {
        return try {
            val response = api.kirimAbsensi(
                AbsensiRequest(
                    nama = nama,
                    nim = nim,
                    mataKuliah = entity.mataKuliah,
                    waktu = entity.waktu,
                    latitude = entity.latitude,
                    longitude = entity.longitude,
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
}
