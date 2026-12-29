# SewaNada Mobile - Marketplace Sewa Alat Musik

Aplikasi Android untuk menyewa dan menyewakan alat musik. Penyewa mencari dan memesan alat berdasarkan rentang tanggal, pemilik toko mengelola alat dan pesanan masuk, dan admin mengelola kategori serta pengguna.

**Penyusun:** Luthfi Alqorni (NIM 20240140092)
**Project:** Project Akhir Pengembangan Aplikasi Mobile 2026
**Repository backend:** [0092_API_SewaNada](https://github.com/Luthfi092/0092_API_SewaNada)

## 1. Teknologi

| Bagian | Teknologi |
|---|---|
| Bahasa dan UI | Kotlin, Jetpack Compose (Material 3, tema gelap) |
| Arsitektur | MVVM (ViewModel + StateFlow), Repository |
| Navigasi | Navigation Compose (tiga grafik: renter, owner, admin) |
| Jaringan | Retrofit, Gson, OkHttp (Interceptor + Authenticator untuk auto-refresh JWT) |
| Penyimpanan klien | DataStore (sesi), Coil (cache gambar), berkas lokal (nota TXT) |
| Backend | REST API Node.js + Express + MySQL (repository terpisah) |

Aplikasi tidak memakai Room dan tidak memakai XML layout.

## 2. Cara Menjalankan

Aplikasi membutuhkan backend yang aktif. Jalankan dulu backend sesuai README repository API: [0092_API_SewaNada](https://github.com/Luthfi092/0092_API_SewaNada).

1. Buka folder proyek ini di Android Studio, lalu Sync Gradle.
2. Atur alamat server di `Config.kt`:
   - Emulator tanpa adb: `BASE_URL = "http://10.0.2.2:3000/"`
   - Emulator dengan adb reverse: jalankan `adb reverse tcp:3000 tcp:3000` (ulangi setiap emulator di-restart) lalu pakai `BASE_URL = "http://localhost:3000/"`
3. Jalankan aplikasi (Run) pada emulator Android API 26 ke atas.

**Akun demo** (sandi semuanya `password123`)

| Peran | Email |
|---|---|
| Admin | admin@sewanada.com |
| Owner | owner1@sewanada.com, owner2@sewanada.com |
| Renter | renter1@sewanada.com, renter2@sewanada.com |

## 3. Progress Mingguan (Weekly Progress)


### Minggu 1 ([16/11/26] - [16/11/26])

- **Inisialisasi Proyek**: Pembuatan ulang proyek Android SewaNada dengan Jetpack Compose.

### Minggu 2 ([27/11/26] - [27/11/26])

- **Konfigurasi Proyek**: Izin internet dan akses HTTP lokal pada manifest, dependensi (Navigation, DataStore, Retrofit, Gson, OkHttp, Coil), konfigurasi Gradle dan JDK, nama aplikasi, serta string pencarian dan kategori.
- **Tema Aplikasi**: Skema warna kustom pada tema aplikasi.
- **Lapisan Data**: Antarmuka ApiService untuk seluruh endpoint API, AppRepository, dan konfigurasi `BASE_URL`.
- **Komponen UI & Autentikasi**: Komponen UI bersama dan fungsi utilitas, AuthViewModel, serta layar login dan registrasi.
- **Navigasi & Entry Point**: Navigasi aplikasi dengan pengelolaan rute, serta inisialisasi ServiceLocator dan AppRoot pada MainActivity.
- **Fitur Admin**: Layar admin dan ViewModel untuk manajemen kategori dan pengguna.

### Minggu 3 ([23/12/26] - [24/12/26])

- **Model Data**: Model data JSON untuk seluruh endpoint API.
- **Penyimpanan Sesi**: Penyimpanan access token, refresh token, dan data peran pengguna dengan DataStore.
- **Auto-Refresh Token**: ServiceLocator dengan interceptor yang menyisipkan token pada setiap request, serta authenticator yang memperbarui token otomatis saat server membalas 401.
- **Entry Point Aplikasi**: Kelas Application untuk inisialisasi ServiceLocator.
- **Tema Aplikasi**: Tema gelap satu mode dengan latar hitam dan teks putih.




### Minggu 4 ([25/12/26] - [29/12/26])

- **Fitur Penyewa**: ViewModel dan layar katalog dengan pencarian, filter kategori dan rentang tanggal, detail alat, form sewa dengan date picker dan estimasi biaya, riwayat sewa, pembatalan pesanan, serta tulis, ubah, dan hapus review.
- **File Storage Lokal**: Penyimpanan dan pembacaan nota sewa dalam format TXT di penyimpanan internal perangkat.
- **Fitur Owner**: Daftar alat saya, form tambah dan ubah alat dengan foto dari galeri (dikompres sebelum diunggah), serta pesanan masuk dengan aksi setujui, tolak, serahkan, terima kembali, dan penanda pembayaran lunas.
- **Profil Pengguna**: Lihat dan ubah profil serta keluar dengan konfirmasi.
