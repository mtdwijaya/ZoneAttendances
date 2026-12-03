package com.example.zonaabsensi.config

import com.example.zonaabsensi.BuildConfig

/**
 * Kredensial login diambil dari secrets.properties (tidak di-commit).
 */
object AuthConfig {
    val NAMA: String = BuildConfig.AUTH_NAMA
    val NIM: String = BuildConfig.AUTH_NIM
    val PASSWORD: String = BuildConfig.AUTH_PASSWORD

    fun matches(nama: String, nim: String, password: String): Boolean {
        if (NAMA.isBlank() || NIM.isBlank() || PASSWORD.isBlank()) return false
        return nama.trim().equals(NAMA, ignoreCase = true) &&
            nim.trim() == NIM &&
            password == PASSWORD
    }
}
