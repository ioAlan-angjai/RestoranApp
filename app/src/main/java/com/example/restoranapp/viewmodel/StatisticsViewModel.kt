package com.example.restoranapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restoranapp.data.api.RetrofitClient
import com.example.restoranapp.data.model.Order
import com.example.restoranapp.data.repository.OrderRepository
import com.example.restoranapp.utils.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel pengelola laporan statistik harian transaksi berdasarkan zona waktu WIB.
 */
class StatisticsViewModel : ViewModel() {
    private val repository = OrderRepository(RetrofitClient.apiService)

    // State daftar pesanan terfilter
    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    // State tanggal aktif yang dipilih (YYYY-MM-DD)
    private val _selectedDateString = MutableStateFlow(DateUtils.getTodayWibString())
    val selectedDateString: StateFlow<String> = _selectedDateString.asStateFlow()

    // State indikator loading
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // State pesan error
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        // Pemuatan awal statistik tanggal hari ini
        loadStatistics(DateUtils.getTodayWibString())
    }

    // Menentukan tanggal aktif dan memuat ulang statistik
    fun setSelectedDate(dateString: String) {
        _selectedDateString.value = dateString
        loadStatistics(dateString)
    }

    // Memuat data statistik dari API berdasarkan range tanggal_awal & tanggal_akhir (WIB)
    fun loadStatistics(dateString: String? = null) {
        val targetDate = dateString ?: _selectedDateString.value
        _selectedDateString.value = targetDate

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.getPesananList(
                tanggalAwal = targetDate,
                tanggalAkhir = targetDate
            )
            result.onSuccess { fetchedOrders ->
                // Memfilter pesanan yang benar-benar cocok dengan tanggal WIB target
                val filtered = fetchedOrders.filter { order ->
                    val wibDate = DateUtils.formatToWibDate(order.dibuatPada)
                    wibDate == targetDate || targetDate.isEmpty()
                }
                _orders.value = filtered
            }.onFailure { e ->
                _errorMessage.value = e.localizedMessage ?: "Gagal memuat statistik pesanan"
                _orders.value = emptyList()
            }
            _isLoading.value = false
        }
    }

    // Hitung total pesanan harian
    val totalPesananHarian: Int
        get() = _orders.value.size

    // Hitung jumlah pesanan berstatus BARU
    val countBaru: Int
        get() = _orders.value.count { (it.status ?: "").equals("BARU", true) }

    // Hitung jumlah pesanan berstatus DIPROSES
    val countDiproses: Int
        get() = _orders.value.count {
            val s = it.status ?: ""
            s.equals("DIPROSES", true) || s.equals("PROSES", true)
        }

    // Hitung jumlah pesanan berstatus SELESAI
    val countSelesai: Int
        get() = _orders.value.count {
            val s = it.status ?: ""
            s.equals("SELESAI", true) || s.equals("SIAP", true)
        }

    // Hitung jumlah pesanan berstatus DIBATALKAN
    val countDibatalkan: Int
        get() = _orders.value.count { (it.status ?: "").equals("DIBATALKAN", true) }

    // Hitung total nilai rupiah transaksi dari pesanan berstatus SELESAI saja
    val nilaiPesananSelesai: Int
        get() = _orders.value
            .filter {
                val s = it.status ?: ""
                s.equals("SELESAI", true) || s.equals("SIAP", true)
            }
            .sumOf { it.totalHarga ?: 0 }
}
