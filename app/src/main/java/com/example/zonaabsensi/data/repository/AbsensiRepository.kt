package com.example.zonaabsensi.data.repository

import com.example.zonaabsensi.config.MahasiswaCatalog
import com.example.zonaabsensi.data.local.AbsensiDao
import com.example.zonaabsensi.data.local.AbsensiEntity
import com.example.zonaabsensi.data.local.IzinDao
import com.example.zonaabsensi.data.local.IzinEntity
import com.example.zonaabsensi.data.local.JenisIzin
import com.example.zonaabsensi.data.local.StatusIzin
import com.example.zonaabsensi.data.prefs.UserPreferences
import com.example.zonaabsensi.data.remote.AbsensiApi
import com.example.zonaabsensi.data.remote.AbsensiRequest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.util.Calendar

data class RekapMk(
    val mataKuliah: String,
    val hadir: Int,
    val izin: Int,
    val sakit: Int
)

sealed class RiwayatItem {
    abstract val sortTime: Long
    abstract val key: String

    data class Absensi(val entity: AbsensiEntity) : RiwayatItem() {
        override val sortTime: Long get() = entity.waktu
        override val key: String get() = "absen-${entity.id}"
    }

    data class Izin(val entity: IzinEntity) : RiwayatItem() {
        override val sortTime: Long get() = entity.tanggalMillis
        override val key: String get() = "izin-${entity.id}"
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AbsensiRepository(
    private val dao: AbsensiDao,
    private val izinDao: IzinDao,
    private val api: AbsensiApi,
    private val userPreferences: UserPreferences
) {
    fun observeAbsensi(): Flow<List<AbsensiEntity>> =
        userPreferences.profile.flatMapLatest { profile ->
            if (!profile.isLoggedIn || profile.nim.isBlank()) {
                flowOf(emptyList())
            } else {
                dao.observeByNim(profile.nim)
            }
        }

    fun observeById(id: Long): Flow<AbsensiEntity?> = dao.observeById(id)

    fun observeIzinById(id: Long): Flow<IzinEntity?> = izinDao.observeById(id)

    fun observeActiveSession(): Flow<AbsensiEntity?> =
        userPreferences.profile.flatMapLatest { profile ->
            if (!profile.isLoggedIn || profile.nim.isBlank()) {
                flowOf(null)
            } else {
                dao.observeActiveSession(profile.nim)
            }
        }

    fun observeRiwayat(): Flow<List<RiwayatItem>> =
        userPreferences.profile.flatMapLatest { profile ->
            if (!profile.isLoggedIn || profile.nim.isBlank()) {
                flowOf(emptyList())
            } else {
                combine(
                    dao.observeByNim(profile.nim),
                    izinDao.observeByNim(profile.nim)
                ) { absensi, izin ->
                    buildList {
                        absensi.forEach { add(RiwayatItem.Absensi(it)) }
                        izin.forEach { add(RiwayatItem.Izin(it)) }
                    }.sortedByDescending { it.sortTime }
                }
            }
        }

    fun observeRekap(): Flow<List<RekapMk>> =
        userPreferences.profile.flatMapLatest { profile ->
            if (!profile.isLoggedIn || profile.nim.isBlank()) {
                flowOf(emptyList())
            } else {
                val krs = MahasiswaCatalog.krsForNim(profile.nim)
                combine(
                    dao.observeByNim(profile.nim),
                    izinDao.observeByNim(profile.nim)
                ) { absensi, izinList ->
                    krs.map { mk ->
                        val hadir = absensi.count { it.mataKuliah == mk }
                        val izin = izinList.count {
                            it.mataKuliah == mk &&
                                it.jenisEnum == JenisIzin.IZIN &&
                                it.statusEnum == StatusIzin.DISETUJUI
                        }
                        val sakit = izinList.count {
                            it.mataKuliah == mk &&
                                it.jenisEnum == JenisIzin.SAKIT &&
                                it.statusEnum == StatusIzin.DISETUJUI
                        }
                        RekapMk(mk, hadir, izin, sakit)
                    }
                }
            }
        }

    suspend fun getActiveSession(): AbsensiEntity? {
        val nim = currentNim() ?: return null
        return dao.getActiveSession(nim)
    }

    suspend fun sudahAbsenHariIni(
        mataKuliah: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        val nim = currentNim() ?: return false
        val (start, end) = dayBounds(nowMillis)
        return dao.countForCourseOnDay(nim, mataKuliah, start, end) > 0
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

        val active = dao.getActiveSession(profile.nim)
        if (active != null) {
            return CheckInResult.HarusCheckout(active.mataKuliah)
        }

        if (sudahAbsenHariIni(mataKuliah)) {
            return CheckInResult.SudahAbsen
        }

        val entity = AbsensiEntity(
            nim = profile.nim,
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

        val active = dao.getActiveSession(profile.nim) ?: return CheckOutResult.TidakAdaSesi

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

    suspend fun ajukanIzin(
        mataKuliah: String,
        jenis: JenisIzin,
        tanggalMillis: Long,
        alasan: String,
        buktiUri: String?
    ): AjukanIzinResult {
        val profile = userPreferences.profile.first()
        if (!profile.isLoggedIn || profile.nim.isBlank()) {
            return AjukanIzinResult.ProfilBelumLengkap
        }
        if (mataKuliah.isBlank() || alasan.isBlank()) {
            return AjukanIzinResult.DataTidakLengkap
        }

        val (start, end) = dayBounds(tanggalMillis)
        if (dao.countForCourseOnDay(profile.nim, mataKuliah, start, end) > 0) {
            return AjukanIzinResult.SudahCheckIn
        }
        if (izinDao.countForCourseOnDay(profile.nim, mataKuliah, start, end) > 0) {
            return AjukanIzinResult.SudahAdaPengajuan
        }

        val entity = IzinEntity(
            nim = profile.nim,
            mataKuliah = mataKuliah,
            jenis = jenis.name,
            tanggalMillis = start,
            alasan = alasan.trim(),
            buktiUri = buktiUri,
            status = StatusIzin.MENUNGGU.name
        )
        izinDao.insert(entity)
        return AjukanIzinResult.Berhasil
    }

    suspend fun setujuiIzin(id: Long): Boolean {
        val entity = izinDao.getById(id) ?: return false
        izinDao.update(entity.copy(status = StatusIzin.DISETUJUI.name))
        return true
    }

    suspend fun tolakIzin(id: Long): Boolean {
        val entity = izinDao.getById(id) ?: return false
        izinDao.update(entity.copy(status = StatusIzin.DITOLAK.name))
        return true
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

    private suspend fun currentNim(): String? {
        val profile = userPreferences.profile.first()
        return profile.nim.takeIf { profile.isLoggedIn && it.isNotBlank() }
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

sealed interface AjukanIzinResult {
    data object Berhasil : AjukanIzinResult
    data object ProfilBelumLengkap : AjukanIzinResult
    data object DataTidakLengkap : AjukanIzinResult
    data object SudahCheckIn : AjukanIzinResult
    data object SudahAdaPengajuan : AjukanIzinResult
}
