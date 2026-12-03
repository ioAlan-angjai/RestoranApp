package com.example.restoranapp.data.model

import com.google.gson.annotations.SerializedName

data class Menu(
    @SerializedName("kode_makanan")
    val kodeMakanan: String? = "",
    @SerializedName("nama_makanan")
    val namaMakanan: String? = "",
    @SerializedName("harga_rupiah")
    val hargaRupiah: Int? = 0,
)
