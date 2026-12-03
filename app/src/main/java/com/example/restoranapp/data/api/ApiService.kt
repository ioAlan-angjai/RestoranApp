package com.example.restoranapp.data.api

import com.example.restoranapp.data.model.CreateOrderRequest
import com.example.restoranapp.data.model.GenericResponse
import com.example.restoranapp.data.model.Menu
import com.example.restoranapp.data.model.MenuResponse
import com.example.restoranapp.data.model.OrderDetailResponse
import com.example.restoranapp.data.model.OrderListResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

/**
 * Interface Retrofit penentu kontrak endpoint REST API Restoran.
 */
interface ApiService {
    // GET menu.php: Mengambil daftar makanan aktif dari server
    @GET("menu.php")
    suspend fun getMenu(): MenuResponse

    // POST menu.php: Menambahkan makanan baru ke master data
    @POST("menu.php")
    suspend fun createMenu(
        @Body menu: Menu
    ): GenericResponse

    // PUT menu.php: Memperbarui nama dan harga makanan pada master data
    @PUT("menu.php")
    suspend fun updateMenu(
        @Body menu: Menu
    ): GenericResponse

    // DELETE menu.php: Menghapus makanan dari master data berdasarkan kode makanan
    @DELETE("menu.php")
    suspend fun deleteMenu(
        @Query("kode_makanan") kodeMakanan: String
    ): GenericResponse

    // GET pesanan.php: Mengambil hingga 50 riwayat pesanan terbaru (dukungan filter tanggal & pagination)
    @GET("pesanan.php")
    suspend fun getPesananList(
        @Query("sebelum") sebelum: String? = null,
        @Query("tanggal_awal") tanggalAwal: String? = null,
        @Query("tanggal_akhir") tanggalAkhir: String? = null
    ): OrderListResponse

    // GET pesanan.php?id={id}: Mengambil detail rincian item pesanan berdasarkan ID
    @GET("pesanan.php")
    suspend fun getPesananById(
        @Query("id") id: String
    ): OrderDetailResponse

    // POST pesanan.php: Mengirim pesanan baru (Header Idempotency-Key & Body CreateOrderRequest)
    @POST("pesanan.php")
    suspend fun createPesanan(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: CreateOrderRequest
    ): GenericResponse

    // PATCH pesanan.php?id={id}: Memperbarui status pesanan (diproses, selesai, dibatalkan)
    @PATCH("pesanan.php")
    suspend fun updatePesananStatus(
        @Query("id") id: String,
        @Body request: Map<String, String>
    ): GenericResponse
}
