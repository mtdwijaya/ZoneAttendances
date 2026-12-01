package com.example.zonaabsensi.config

/**
 * Titik pusat kampus dan radius absensi.
 * UNSRI Kampus Bukit Besar, Palembang (Jl. Srijaya Negara).
 */
object CampusConfig {
    const val LATITUDE = -2.985581
    const val LONGITUDE = 104.731992
    const val RADIUS_METERS = 200f

    val MATA_KULIAH = listOf(
        "Pemrograman Bergerak",
        "Basis Data",
        "Jaringan Komputer",
        "Rekayasa Perangkat Lunak",
        "Kecerdasan Buatan"
    )
}
