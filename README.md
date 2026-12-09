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
AUTH_NAMA=Nama Lengkap
AUTH_NIM=00000000000000
AUTH_PASSWORD=password_anda
```

4. Sync Gradle, lalu Run.

`secrets.properties` **tidak boleh di-commit** (sudah ada di `.gitignore`).

## Catatan

- Login memakai kredensial di `secrets.properties` (lewat `BuildConfig`).
- Mode gelap bisa diaktifkan dari tab **Profil**.
