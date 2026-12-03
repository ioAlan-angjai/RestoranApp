package com.example.restoranapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * Data Model yang merepresentasikan satu item makanan restoran.
 */
data class Menu(
    // Kode makanan unik (contoh: M01, M02)
    @SerializedName("kode_makanan")
    val kodeMakanan: String? = "",

    // Nama makanan (contoh: Nasi Goreng, Mie Ayam)
    @SerializedName("nama_makanan")
    val namaMakanan: String? = "",

    // Harga makanan dalam rupiah (contoh: 18000)
    @SerializedName("harga_rupiah")
    val hargaRupiah: Int? = 0,
)
