package com.example.zonaabsensi.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "absensi")
data class AbsensiEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nim: String = "",
    val mataKuliah: String,
    val waktu: Long,
    val latitude: Double,
    val longitude: Double,
    val jarak: Float,
    val terkirim: Boolean = false,
    val checkOutWaktu: Long? = null,
    val checkOutLatitude: Double? = null,
    val checkOutLongitude: Double? = null
) {
    val isCheckedIn: Boolean get() = checkOutWaktu == null
}
