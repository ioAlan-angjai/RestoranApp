package com.example.restoranapp.data.repository

import com.example.restoranapp.data.api.ApiService
import com.example.restoranapp.data.model.CreateOrderRequest
import com.example.restoranapp.data.model.Order
import com.example.restoranapp.data.model.OrderItem
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.util.UUID

/**
 * Data Holder hasil pagination riwayat pesanan.
 */
data class OrderPage(
    val orders: List<Order>,
    val sebelumBerikutnya: String? = null
)

/**
 * Repository pengelola transaksi dan riwayat pesanan restoran.
 */
class OrderRepository(private val apiService: ApiService) {

    // Mengambil halaman daftar pesanan dan memuat detail rincian item secara paralel
    suspend fun getPesananPage(
        sebelum: String? = null,
        tanggalAwal: String? = null,
        tanggalAkhir: String? = null
    ): Result<OrderPage> = coroutineScope {
        try {
            val response = apiService.getPesananList(sebelum, tanggalAwal, tanggalAkhir)
            val rawList = response.data ?: emptyList()

            // Ambil rincian detail (total harga & items) untuk setiap pesanan secara paralel
            val detailedList = rawList.map { order ->
                async {
                    val id = order.idPesanan ?: ""
                    if (id.isNotEmpty()) {
                        try {
                            val detailRes = apiService.getPesananById(id)
                            val detail = detailRes.data
                            if (detail != null) {
                                Order(
                                    idPesanan = if (!detail.idPesanan.isNullOrEmpty()) detail.idPesanan else order.idPesanan,
                                    noMeja = if (!detail.noMeja.isNullOrEmpty()) detail.noMeja else order.noMeja,
                                    status = if (!detail.status.isNullOrEmpty()) detail.status else order.status,
                                    totalHarga = detail.totalHarga ?: order.totalHarga ?: 0,
                                    dibuatPada = if (!detail.dibuatPada.isNullOrEmpty()) detail.dibuatPada else order.dibuatPada,
                                    items = detail.items ?: order.items ?: emptyList()
                                )
                            } else {
                                order
                            }
                        } catch (e: Exception) {
                            order
                        }
                    } else {
                        order
                    }
                }
            }.awaitAll()

            Result.success(OrderPage(detailedList, response.sebelumBerikutnya))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Mengambil daftar pesanan terkayai
    suspend fun getPesananList(
        sebelum: String? = null,
        tanggalAwal: String? = null,
        tanggalAkhir: String? = null
    ): Result<List<Order>> {
        val pageResult = getPesananPage(sebelum, tanggalAwal, tanggalAkhir)
        return pageResult.map { it.orders }
    }

    // Mengambil detail rincian pesanan berdasarkan ID (GET pesanan.php?id={id})
    suspend fun getPesananById(id: String): Result<Order> {
        return try {
            val response = apiService.getPesananById(id)
            val order = response.data
            if (order != null) {
                Result.success(order)
            } else {
                Result.failure(Exception("Pesanan tidak ditemukan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Membuat pesanan baru ke API (POST pesanan.php dengan Idempotency-Key UUID)
    suspend fun createPesanan(noMeja: Int, items: List<OrderItem>): Result<Boolean> {
        return try {
            val idempotencyKey = UUID.randomUUID().toString()
            val request = CreateOrderRequest(noMeja = noMeja, items = items)
            val response = apiService.createPesanan(idempotencyKey, request)
            if (response.status == true || response.message != null || response.data != null) {
                Result.success(true)
            } else {
                Result.failure(Exception("Gagal membuat pesanan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Memperbarui status pesanan (PATCH pesanan.php?id={id})
    suspend fun updateStatus(id: String, status: String): Result<Boolean> {
        return try {
            val body = mapOf("status" to status)
            val response = apiService.updatePesananStatus(id, body)
            if (response.status == true || response.message != null || response.data != null) {
                Result.success(true)
            } else {
                Result.failure(Exception("Gagal mengubah status pesanan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
