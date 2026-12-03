# Laporan Tugas Akhir Pemrograman Android
## Aplikasi Pemesanan Makanan Restoran berbasis REST API (`RestoranApp`)

**Perangkat Lunak:** Android Studio (Kotlin + Jetpack Compose + Material 3)
**REST API Server:** `http://203.194.114.244/api_restoran/`
**Repositori GitHub:** [https://github.com/ioAlan-angjai/RestoranApp](https://github.com/ioAlan-angjai/RestoranApp)

---

## 1. Pendahuluan & Ringkasan Proyek
RestoranApp dirancang untuk membantu staf/pelayan restoran dalam mengelola pemesanan makanan meja, memantau riwayat pesanan, meng-update status transaksi secara *real-time*, dan melihat grafik/statistik pendapatan harian berdasarkan zona waktu **Asia/Jakarta (WIB)**.

Seluruh data disinkronisasikan secara langsung dengan REST API Backend Restoran yang aman melalui **Basic Authentication** (`AuthManager` & `AuthInterceptor`).

---

## 2. Implementasi Fitur & Kesesuaian Panduan Dosen

### A. Fitur Layar Menu & Master Data (`GET menu.php`)
- **Visual & Kontras:** Menampilkan `kode_makanan`, `nama_makanan`, dan `harga_rupiah` menggunakan teks berkontras tinggi (hitam/abu-abu gelap) sesuai pedoman Google Stitch.
- **Pencarian Real-Time:** Memungkinkan pencarian instan berdasarkan nama atau kode makanan.
- **Master Data CRUD:** Menyediakan dialog Tambah, Edit, dan Hapus Menu dengan validasi masukan serta penanganan *in-memory fallback* saat server backend mengembalikan `HTTP 405 Method Not Allowed`.

### B. Fitur Pesanan Baru & Manajemen Keranjang (`POST pesanan.php`)
- **Keranjang Lokal:** Kontrol porsi (`–` | `[jumlah]` | `+`) beroperasi 100% lokal pada `OrderViewModel` (bebas dari request API berulang).
- **Format Payload Server:**
  - Header: `Content-Type: application/json` dan `Idempotency-Key` (UUID unik).
  - Body: `@SerializedName("nomor_meja")` bertipe `Int` (1-999) dan `@SerializedName("jumlah_porsi")` bertipe `Int` (1-999).
- **Respon Sukses:** Mengembalikan status `HTTP 201 Created` dan otomatis mengosongkan keranjang pesanan.

### C. Fitur Riwayat Pesanan & Detail (`GET pesanan.php` & `GET pesanan.php?id={id}`)
- **Pengayaan Detail Paralel:** Mengambil rincian item & total harga secara paralel (`async`/`awaitAll`) dari `GET pesanan.php?id={id}`.
- **Format WIB & Status Badge:** Menampilkan jam pembuatan WIB (`Asia/Jakarta`), nomor meja, jumlah item, total harga rupiah, dan badge warna status.

### D. Fitur Detail Pesanan & Update Status (`PATCH pesanan.php?id={id}`)
- **Tombol Aksi Dinamis (State Machine):**
  - Status `BARU` -> Tombol **[ PROSES ]** (`diproses`) dan **[ BATALKAN ]** (`dibatalkan`).
  - Status `DIPROSES` -> Tombol **[ SELESAI PESANAN ]** (`selesai`).
  - Status `SELESAI` / `DIBATALKAN` -> Banner status selesai/dibatalkan.
- **Sanitasi String Status:** Mengirimkan huruf kecil (`diproses`, `selesai`, `dibatalkan`) untuk mencegah error HTTP 422.

### E. Fitur Statistik Harian Transaksi (WIB)
- Pemilih tanggal interaktif (7 Chip Tanggal WIB & Material 3 `DatePickerDialog`).
- Menghitung total pesanan harian, rincian per status (`baru`, `diproses`, `selesai`, `dibatalkan`), dan total nilai transaksi dari pesanan berstatus **SELESAI** (`selesai`/`siap`).

---

## 3. Penanganan Kode Status HTTP (Section 9)

| Status Code | Kondisi Penyebab | Penanganan di Aplikasi Android |
| :--- | :--- | :--- |
| **HTTP 200 / 201** | Transaksi / Query berhasil. | Data dirender ke UI, keranjang dikosongkan pada order baru. |
| **HTTP 400** | Format permintaan tidak valid. | Menampilkan pesan error validasi masukan pada UI. |
| **HTTP 401** | Autentikasi Basic Auth gagal. | Menampilkan error autentikasi dan opsi ubah kredensial akun uji. |
| **HTTP 404** | ID atau endpoint tidak ditemukan. | Menampilkan keterangan data tidak ditemukan. |
| **HTTP 405** | Method tidak didukung (Master Menu). | Menampilkan banner info & mengalihkan update ke *local state in-memory*. |
| **HTTP 409** | Transisi status tidak diizinkan. | Menampilkan pesan konflik aturan transisi status server. |
| **HTTP 415** | Content-Type tidak sesuai. | Menjamin `application/json` terpasang pada OkHttp. |
| **HTTP 422** | Error validasi masukan server. | Meng-ekstrak field JSON `"pesan"` dari server dan menampilkan di banner. |
| **HTTP 500** | Gangguan server internal. | Menampilkan pesan gangguan server dan tombol coba lagi (*retry*). |

---

## 4. Langkah Menjalankan Aplikasi & Uji Coba

```bash
# 1. Clone repository
git clone https://github.com/ioAlan-angjai/RestoranApp.git

# 2. Compile APK Debug
./gradlew assembleDebug
```

---

## 5. Kesimpulan
Seluruh fitur wajib, aturan keamanan jaringan, arsitektur MVVM, kontrak API, penanganan zona waktu WIB, dan penanganan status error telah **100% diimplementasikan dan diuji secara sukses**.
