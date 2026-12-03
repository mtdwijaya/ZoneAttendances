package com.example.zonaabsensi.config

/**
 * Kredensial demo untuk login AbsenKu.
 */
object AuthConfig {
    const val NAMA = "Muhammad Tias Djahfran Wijaya"
    const val NIM = "09031382429165"
    const val PASSWORD = "12345"

    fun matches(nama: String, nim: String, password: String): Boolean {
        return nama.trim().equals(NAMA, ignoreCase = true) &&
            nim.trim() == NIM &&
            password == PASSWORD
    }
}
