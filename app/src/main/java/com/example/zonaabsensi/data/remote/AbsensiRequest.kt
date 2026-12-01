package com.example.zonaabsensi.data.remote

data class AbsensiRequest(
    val nama: String,
    val nim: String,
    val mataKuliah: String,
    val waktu: Long,
    val latitude: Double,
    val longitude: Double,
    val jarak: Float
)
