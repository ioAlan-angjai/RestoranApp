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

class StatisticsViewModel : ViewModel() {
    private val repository = OrderRepository(RetrofitClient.apiService)

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _selectedDateString = MutableStateFlow(DateUtils.getTodayWibString())
    val selectedDateString: StateFlow<String> = _selectedDateString.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        // Initial fetch with default date
        loadStatistics(DateUtils.getTodayWibString())
    }

    fun setSelectedDate(dateString: String) {
        _selectedDateString.value = dateString
        loadStatistics(dateString)
    }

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
                // Filter specifically by WIB date string matching targetDate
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

    val totalPesananHarian: Int
        get() = _orders.value.size

    val countBaru: Int
        get() = _orders.value.count { (it.status ?: "").equals("BARU", true) }

    val countDiproses: Int
        get() = _orders.value.count {
            val s = it.status ?: ""
            s.equals("DIPROSES", true) || s.equals("PROSES", true)
        }

    val countSelesai: Int
        get() = _orders.value.count {
            val s = it.status ?: ""
            s.equals("SELESAI", true) || s.equals("SIAP", true)
        }

    val countDibatalkan: Int
        get() = _orders.value.count { (it.status ?: "").equals("DIBATALKAN", true) }

    val nilaiPesananSelesai: Int
        get() = _orders.value
            .filter {
                val s = it.status ?: ""
                s.equals("SELESAI", true) || s.equals("SIAP", true)
            }
            .sumOf { it.totalHarga ?: 0 }
}
