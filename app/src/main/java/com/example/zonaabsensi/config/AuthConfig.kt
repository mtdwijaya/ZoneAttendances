package com.example.zonaabsensi.config

/**
 * Autentikasi demo memakai katalog mahasiswa (kelas + KRS simulasi).
 */
object AuthConfig {
    fun matches(nama: String, nim: String, password: String): Boolean =
        MahasiswaCatalog.findByCredentials(nama, nim, password) != null

    fun resolve(nama: String, nim: String, password: String): MahasiswaDemo? =
        MahasiswaCatalog.findByCredentials(nama, nim, password)
}
