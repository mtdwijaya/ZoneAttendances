# ZonaAbsensi (AbsenKu)

Aplikasi absensi lokasi kampus berbasis Android (Jetpack Compose).

## Persyaratan

- **Android Studio Quail 4 (2026.1.4) atau lebih baru**  
  Proyek memakai **AGP 9.4.1** + **Gradle 9.6**. Studio lama (mis. Iguana yang hanya sampai AGP 8.3) akan gagal sync dengan error *incompatible Android Gradle plugin*.
- JDK yang dibundle Android Studio (disarankan JDK 17+)

Jika muncul error AGP incompatible: **Help → Check for Updates** (atau unduh Android Studio terbaru dari [developer.android.com/studio](https://developer.android.com/studio)), lalu **File → Sync Project with Gradle Files**.

## Setup setelah clone

1. Buka folder proyek di Android Studio.
2. File `secrets.properties` dibuat otomatis dari `secrets.properties.example` saat sync pertama (jika belum ada).
3. Edit `secrets.properties` di root proyek:

```properties
MAPS_API_KEY=key_google_maps_anda
```

4. Sync Gradle, lalu Run.

`secrets.properties` **tidak boleh di-commit** (sudah ada di `.gitignore`).

## Akun demo (KRS + kelas)

Login memakai katalog di `MahasiswaCatalog` (password semua: `123456`):

| Nama | NIM | Kelas | KRS |
|------|-----|-------|-----|
| Muhammad Tias Djahfran Wijaya | 09031382429165 | SIBIL 5A | Pemrograman Bergerak, Basis Data, Jaringan Komputer |
| Muhammad Aidil Ramadhan | 09031382429157 | SIBIL 5B | Basis Data, Rekayasa Perangkat Lunak, Kecerdasan Buatan |
| Dina Zalfa Khairunnisa | 09031282429036 | SIBIL 5A | Pemrograman Bergerak, Rekayasa Perangkat Lunak, Kecerdasan Buatan |
| R. A. Nabila Mardhiyyah Putri | 09031282429114 | SIBIL 5B | Pemrograman Bergerak, Basis Data, Kecerdasan Buatan |

MK di tab Absen mengikuti KRS mahasiswa yang login.

## Fitur

- Absen check-in/out berbasis GPS + radius kampus
- Riwayat absensi + kirim ulang
- Ajukan izin/sakit (MK, tanggal, alasan, foto opsional) + badge status
- Rekap sederhana per MK (hadir / izin / sakit)
- Profil (kelas, edit nama/NIM, mode gelap)
