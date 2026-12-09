package com.example.zonaabsensi.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class JenisIzin {
    IZIN,
    SAKIT
}

enum class StatusIzin {
    MENUNGGU,
    DISETUJUI,
    DITOLAK
}

@Entity(tableName = "izin")
data class IzinEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nim: String,
    val mataKuliah: String,
    val jenis: String,
    val tanggalMillis: Long,
    val alasan: String,
    val buktiUri: String? = null,
    val status: String = StatusIzin.MENUNGGU.name,
    val dibuatPada: Long = System.currentTimeMillis()
) {
    val jenisEnum: JenisIzin
        get() = runCatching { JenisIzin.valueOf(jenis) }.getOrDefault(JenisIzin.IZIN)

    val statusEnum: StatusIzin
        get() = runCatching { StatusIzin.valueOf(status) }.getOrDefault(StatusIzin.MENUNGGU)
}
