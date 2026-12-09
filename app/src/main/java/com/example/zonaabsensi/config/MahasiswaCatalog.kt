package com.example.zonaabsensi.config

/**
 * Data mahasiswa + kelas (rombongan belajar) + KRS simulasi untuk demo integrasi akademik.
 * Bukan ruangan — contoh: SIBIL 5A.
 */
data class MahasiswaDemo(
    val nama: String,
    val nim: String,
    val password: String,
    val kelas: String,
    val krs: List<String>
)

object MahasiswaCatalog {
    val mahasiswa: List<MahasiswaDemo> = listOf(
        MahasiswaDemo(
            nama = "Muhammad Tias Djahfran Wijaya",
            nim = "09031382429165",
            password = "123456",
            kelas = "SIBIL 5A",
            krs = listOf(
                "Pemrograman Bergerak",
                "Basis Data",
                "Jaringan Komputer"
            )
        ),
        MahasiswaDemo(
            nama = "Muhammad Aidil Ramadhan",
            nim = "09031382429157",
            password = "123456",
            kelas = "SIBIL 5B",
            krs = listOf(
                "Basis Data",
                "Rekayasa Perangkat Lunak",
                "Kecerdasan Buatan"
            )
        ),
        MahasiswaDemo(
            nama = "Dina Zalfa Khairunnisa",
            nim = "09031282429036",
            password = "123456",
            kelas = "SIBIL 5A",
            krs = listOf(
                "Pemrograman Bergerak",
                "Rekayasa Perangkat Lunak",
                "Kecerdasan Buatan"
            )
        ),
        MahasiswaDemo(
            nama = "R. A. Nabila Mardhiyyah Putri",
            nim = "09031282429114",
            password = "123456",
            kelas = "SIBIL 5B",
            krs = listOf(
                "Pemrograman Bergerak",
                "Basis Data",
                "Kecerdasan Buatan"
            )
        )
    )

    fun findByCredentials(nama: String, nim: String, password: String): MahasiswaDemo? {
        val n = nama.trim()
        val id = nim.trim()
        return mahasiswa.firstOrNull {
            it.nim == id &&
                it.password == password &&
                it.nama.equals(n, ignoreCase = true)
        }
    }

    fun findByNim(nim: String): MahasiswaDemo? =
        mahasiswa.firstOrNull { it.nim == nim.trim() }

    fun krsForNim(nim: String): List<String> =
        findByNim(nim)?.krs.orEmpty()
}
