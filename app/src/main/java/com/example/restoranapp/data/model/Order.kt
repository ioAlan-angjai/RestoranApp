package com.example.restoranapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * Data Model rincian item dalam pesanan.
 */
data class OrderItem(
    @SerializedName("kode_makanan")
    val kodeMakanan: String? = "",
    @SerializedName("jumlah_porsi")
    val jumlah: Int? = 0,
    @SerializedName("nama_makanan")
    val namaMakanan: String? = "",
    @SerializedName("harga_satuan_rupiah")
    val hargaSatuan: Int? = 0,
    @SerializedName("subtotal_rupiah")
    val subtotal: Int? = 0
)

/**
 * Data Model pesanan meja restoran.
 */
data class Order(
    @SerializedName("id")
    val idPesanan: String? = "",
    @SerializedName("nomor_meja")
    val noMeja: String? = "",
    @SerializedName("status")
    val status: String? = "", // baru, diproses, selesai, dibatalkan
    @SerializedName("total_rupiah")
    val totalHarga: Int? = 0,
    @SerializedName("dibuat_pada")
    val dibuatPada: String? = null, // Timestamp ISO-8601 UTC dari server
    @SerializedName("items")
    val items: List<OrderItem>? = null
)

/**
 * Respons wrapper daftar pesanan dari server (termasuk token pagination).
 */
data class OrderListResponse(
    @SerializedName("data")
    val data: List<Order>? = emptyList(),
    @SerializedName("sebelum_berikutnya")
    val sebelumBerikutnya: String? = null
)

/**
 * Respons wrapper detail pesanan tunggal.
 */
data class OrderDetailResponse(
    @SerializedName("data")
    val data: Order? = null
)

/**
 * Payload JSON request untuk membuat pesanan baru (POST pesanan.php).
 */
data class CreateOrderRequest(
    @SerializedName("nomor_meja")
    val noMeja: Int,
    @SerializedName("items")
    val items: List<OrderItem>
)

/**
 * Respons generik dari operasi POST, PUT, PATCH, DELETE.
 */
data class GenericResponse(
    @SerializedName("status")
    val status: Boolean? = null,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("data")
    val data: Any? = null
)
