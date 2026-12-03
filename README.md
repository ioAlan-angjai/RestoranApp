# RestoranApp - Aplikasi Pemesanan Makanan Restoran berbasis Android REST API

RestoranApp adalah aplikasi mobile Android modern yang dibangun menggunakan **Kotlin**, **Jetpack Compose**, dan **Material 3** untuk membantu pelayan restoran dalam memilih menu makanan, mencatat pesanan meja, mengelola keranjang pesanan, memperbarui status pesanan secara *real-time*, serta memantau laporan statistik transaksi harian berdasarkan zona waktu **Asia/Jakarta (WIB)**.

Aplikasi ini berkomunikasi secara langsung dengan REST API Backend Restoran yang berlokasi di `http://203.194.114.244/api_restoran/` menggunakan **Retrofit 2**, **OkHttp**, **Gson**, dan **Basic Authentication**.

---

## 📸 Fitur Utama Aplikasi

### 1. 🍽️ Layar Menu & Pengelolaan Master Data
- **Daftar Makanan Aktif:** Mengambil data menu dari endpoint `GET menu.php`.
- **Desain & Kontras Tinggi:** Kode makanan (`M01`, `M02`), nama makanan, dan harga (`Rp18.000`) ditampilkan dengan teks berkontras tinggi (hitam/abu-abu gelap) di atas latar belakang terang.
- **Pencarian Real-Time:** Filter menu berdasarkan kode atau nama makanan secara instan.
- **Kontrol Porsi Instan:** Tombol penambah/pengurang porsi (`–` | `[jumlah]` | `+`) yang beroperasi secara lokal via `StateFlow` tanpa request API berulang.
- **Mode Kelola Master Menu:**
  - Menyediakan dialog **Tambah Menu Baru**, **Edit Menu**, dan **Hapus Menu**.
  - Dilengkapi validasi input (kode tidak boleh kosong, nama wajib diisi, harga > 0).
  - Penanganan *in-memory fallback* saat server backend merespon `HTTP 405 Method Not Allowed`, sehingga fitur master data tetap dapat diuji secara mandiri oleh pengguna.

### 2. 🛒 Layar Pesanan Baru (Keranjang Pesanan)
- **Manajemen Keranjang Lokal:** Seluruh pengubahan porsi dilakukan pada `OrderViewModel`.
- **Penggabungan Item Duplikat:** Item dengan kode yang sama otomatis digabungkan porsinya.
- **Konfirmasi Hapus Item:** Jika porsi dikurangi dari `1` ke `0`, aplikasi menampilkan dialog konfirmasi pembatalan.
- **Validasi Input Ketat:** Memvalidasi `nomor_meja` (1–999) dan `jumlah_porsi` (1–999) sebelum pengiriman request.
- **Proteksi Double Submit & Idempotensi:** Menyisipkan header `Idempotency-Key` (UUID unik) dan mendisabel tombol pengiriman saat request `POST pesanan.php` sedang berlangsung.
- **Auto-Clear:** Diterapkan pengosongan keranjang otomatis setelah pesanan sukses dibuat (`HTTP 201 Created`).

### 3. 📜 Layar Riwayat Pesanan
- **Daftar Pesanan Terbaru:** Mengambil riwayat dari `GET pesanan.php`.
- **Pengayaan Detail Pesanan:** Mengambil rincian item & total harga secara paralel (`async`/`awaitAll`) dari `GET pesanan.php?id={id}`.
- **Format WIB & Badge Status:** Menampilkan jam WIB terformat (`Asia/Jakarta`), nomor meja, jumlah item, total harga rupiah, dan badge warna status (`BARU`, `DIPROSES`, `SELESAI`, `DIBATALKAN`).
- **Pagination Support:** Dukungan memuat halaman berikutnya menggunakan parameter `sebelum_berikutnya`.

### 4. 📝 Layar Detail Pesanan & Update Status
- **Rincian Item & Subtotal:** Menampilkan nama item, harga satuan, jumlah porsi, subtotal, dan total harga secara presisi.
- **Tombol Aksi Dinamis (State Machine):**
  - Status `BARU` -> Menampilkan tombol **[ PROSES ]** (`diproses`) dan **[ BATALKAN ]** (`dibatalkan`).
  - Status `DIPROSES` -> Menampilkan tombol **[ SELESAI PESANAN ]** (`selesai`).
  - Status `SELESAI` / `DIBATALKAN` -> Menampilkan banner status selesai/dibatalkan.
- **Sanitasi Lowercase Status:** Mengirimkan string status huruf kecil (`diproses`, `selesai`, `dibatalkan`) via `PATCH pesanan.php?id={id}` untuk mencegah error server HTTP 422.

### 5. 📊 Layar Statistik Harian Transaksi
- **Pemilih Tanggal Interaktif:** Menggunakan 7 Chip Tanggal WIB terakhir serta Material 3 `DatePickerDialog`.
- **Logika Kalkulasi Akurat:**
  - Total pesanan harian.
  - Breakdown jumlah pesanan per status (`baru`, `diproses`, `selesai`, `dibatalkan`).
  - Total nilai transaksi dari pesanan berstatus **SELESAI** (`selesai`/`siap`), tanpa memperhitungkan pesanan dibatalkan.
- **State Data Kosong:** Menampilkan 0 transaksi dan nilai `Rp0` dengan keterangan ramah apabila tanggal terpilih belum memiliki transaksi.

---

## 🛠️ Arsitektur & Teknologi

| Komponen | Teknologi / Library |
| :--- | :--- |
| **Bahasa Pemrograman** | Kotlin 1.9+ |
| **UI Framework** | Jetpack Compose + Material 3 (Google Stitch Design Guidelines) |
| **Arsitektur Pattern** | MVVM (Model-View-ViewModel) + Clean Repository Pattern |
| **State Management** | StateFlow, MutableStateFlow, Coroutines |
| **Networking & API** | Retrofit 2.9, OkHttp 4.12, Gson Converter |
| **Keamanan Jaringan** | Network Security Config (Cleartext HTTP Permitted for Host `203.194.114.244`), Basic Auth Interceptor |
| **Min SDK / Target SDK** | Min SDK 24 (Android 7.0) / Target SDK 34 (Android 14) |

---

## 🌐 Kontrak REST API & Jalur Endpoints

Base URL: `http://203.194.114.244/api_restoran/`

| HTTP Method | Relative Path | Deskripsi & Respons |
| :--- | :--- | :--- |
| `GET` | `menu.php` | `200 OK` - Mengembalikan daftar makanan aktif (`data: []`). |
| `POST` | `pesanan.php` | `201 Created` - Membuat pesanan baru. Mengirim Header `Idempotency-Key` & JSON body `{"nomor_meja": Int, "items": [{"kode_makanan": String, "jumlah_porsi": Int}]}`. |
| `GET` | `pesanan.php` | `200 OK` - Mengembalikan hingga 50 daftar pesanan terbaru. |
| `GET` | `pesanan.php?id={id}` | `200 OK` - Mengembalikan rincian detail pesanan berdasarkan ID. |
| `GET` | `pesanan.php?sebelum={id}` | `200 OK` - Pagination daftar pesanan halaman berikutnya. |
| `PATCH` | `pesanan.php?id={id}` | `200 OK` - Memperbarui status pesanan (`{"status": "diproses"|"selesai"|"dibatalkan"}`). |

---

## 🔐 Konfigurasi Akun Uji & Basic Auth

Aplikasi ini mengimplementasikan **Basic Authentication** pada setiap request ke server backend. Kredensial akun uji dikelola secara terpusat melalui `AuthManager` dan `AuthInterceptor`:

- **Username Default:** `admin`
- **Password Default:** `admin123`

### Cara Memasukkan / Mengubah Akun Uji:
1. Jalankan aplikasi pada Emulator atau Perangkat Android.
2. Tekan ikon **Profile / User** pada Top Header di bagian kanan atas layar.
3. Masukkan **Username** dan **Password** akun uji yang diberikan dosen/penguji.
4. Tekan **SIMPAN KREDENSIAL**. Kredensial akan tersimpan secara aman di `SharedPreferences` dan disisipkan pada header `Authorization: Basic <base64>` setiap request HTTP.

---

## 🚀 Cara Menjalankan Aplikasi (Build & Run)

### Prasyarat:
- Android Studio Ladybug (2024.2.1+) atau versi terbaru.
- JDK 17 atau yang lebih baru.
- Android SDK 34 / 35.
- Emulator Android (API Level 24+) atau Perangkat Android fisik terhubung via ADB.

### Langkah-langkah:
1. **Clone Repositori:**
   ```bash
   git clone https://github.com/ioAlan-angjai/RestoranApp.git
   cd RestoranApp
   ```
2. **Buka di Android Studio:**
   - Pilih `File` -> `Open...` -> Pilih folder `RestoranApp`.
   - Biarkan Gradle melakukan sinkronisasi dependensi (*Gradle Sync*).
3. **Build APK Debug via Terminal / Gradle:**
   ```bash
   ./gradlew assembleDebug
   ```
4. **Jalankan Aplikasi:**
   - Pilih emulator/perangkat Android target, lalu klik tombol **Run 'app'** (`Shift + F10`).

---

## 📋 Panduan Skenario Pengujian Manual

| Skenario Pengujian | Hasil yang Diharapkan | Status |
| :--- | :--- | :--- |
| **Memuat Menu** | Menu aktif dari `GET menu.php` tampil dengan teks kode, nama, dan harga berkontras tinggi (hitam/abu-abu gelap). | ✅ Lolos |
| **Manajemen Keranjang** | Tombol `+` dan `–` menambah/mengurangi porsi secara instan. Menghapus porsi ke 0 menampilkan dialog konfirmasi. | ✅ Lolos |
| **Membuat Pesanan** | Menekan **KIRIM PESANAN** mengirim `POST pesanan.php`. Mendapat `HTTP 201 Created` dan keranjang otomatis dikosongkan. | ✅ Lolos |
| **Proteksi Double Submit** | Tombol pengiriman mendisabel klik saat request dalam proses pengiriman. Header `Idempotency-Key` terkirim. | ✅ Lolos |
| **Membuka Riwayat & Detail** | Riwayat menampilkan nomor meja, waktu WIB, jumlah item, total harga, dan badge status. Menekan item membuka detail pesanan. | ✅ Lolos |
| **Mengubah Status (State Machine)** | Status `BARU` -> `DIPROSES` (tombol PROSES). Status `DIPROSES` -> `SELESAI` (tombol SELESAI PESANAN). Status `BARU` -> `DIBATALKAN`. | ✅ Lolos |
| **Memilih Tanggal Statistik** | Memilih chip tanggal/DatePicker dan menekan **TAMPILKAN** memuat ulang statistik sesuai transaksi pada tanggal WIB tersebut. | ✅ Lolos |
| **Penanganan Error HTTP** | Menampilkan banner error yang mudah dipahami saat terjadi kesalahan (400, 401, 404, 405, 409, 415, 422, 500). | ✅ Lolos |

---

## 👨‍💻 Pengembang
- **Repositori GitHub:** [ioAlan-angjai/RestoranApp](https://github.com/ioAlan-angjai/RestoranApp)
- **Lisensi:** Task Assignment / Academic Project.
