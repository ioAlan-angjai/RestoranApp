package com.example.restoranapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restoranapp.data.api.RetrofitClient
import com.example.restoranapp.data.model.Menu
import com.example.restoranapp.data.model.Order
import com.example.restoranapp.data.model.OrderItem
import com.example.restoranapp.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

class OrderViewModel : ViewModel() {
    private val repository = OrderRepository(RetrofitClient.apiService)

    // Cart state for creating order
    private val _cartItems = MutableStateFlow<List<Pair<Menu, Int>>>(emptyList())
    val cartItems: StateFlow<List<Pair<Menu, Int>>> = _cartItems.asStateFlow()

    private val _noMeja = MutableStateFlow("015")
    val noMeja: StateFlow<String> = _noMeja.asStateFlow()

    // Order history list
    private val _orderList = MutableStateFlow<List<Order>>(emptyList())
    val orderList: StateFlow<List<Order>> = _orderList.asStateFlow()

    // Selected order detail
    private val _selectedOrder = MutableStateFlow<Order?>(null)
    val selectedOrder: StateFlow<Order?> = _selectedOrder.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _orderSuccess = MutableStateFlow(false)
    val orderSuccess: StateFlow<Boolean> = _orderSuccess.asStateFlow()

    init {
        fetchOrders()
    }

    /**
     * Mengatur nomor meja dengan format awalan angka unik "01" (contoh: 011, 012, 013, 015).
     */
    fun setNoMeja(meja: String) {
        val clean = meja.trim()
        _noMeja.value = if (clean.startsWith("01") && clean.length >= 3) {
            clean
        } else {
            val num = clean.toIntOrNull() ?: 5
            "01$num"
        }
    }

    fun getItemQuantity(menu: Menu): Int {
        val kode = menu.kodeMakanan ?: ""
        return _cartItems.value.find { (it.first.kodeMakanan ?: "") == kode }?.second ?: 0
    }

    fun addToCart(menu: Menu, quantity: Int = 1) {
        val current = _cartItems.value.toMutableList()
        val menuKode = menu.kodeMakanan ?: ""
        val index = current.indexOfFirst { (it.first.kodeMakanan ?: "") == menuKode }
        if (index >= 0) {
            val existing = current[index]
            val newQty = existing.second + quantity
            if (newQty <= 0) {
                current.removeAt(index)
            } else {
                current[index] = Pair(existing.first, newQty)
            }
        } else {
            if (quantity > 0) {
                current.add(Pair(menu, quantity))
            }
        }
        _cartItems.value = current
    }

    fun updateQuantity(menu: Menu, quantity: Int) {
        val current = _cartItems.value.toMutableList()
        val menuKode = menu.kodeMakanan ?: ""
        val index = current.indexOfFirst { (it.first.kodeMakanan ?: "") == menuKode }
        if (index >= 0) {
            if (quantity <= 0) {
                current.removeAt(index)
            } else {
                current[index] = Pair(current[index].first, quantity)
            }
        } else if (quantity > 0) {
            current.add(Pair(menu, quantity))
        }
        _cartItems.value = current
    }

    fun removeFromCart(menu: Menu) {
        val current = _cartItems.value.toMutableList()
        val menuKode = menu.kodeMakanan ?: ""
        current.removeAll { (it.first.kodeMakanan ?: "") == menuKode }
        _cartItems.value = current
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    val cartTotal: Int
        get() = _cartItems.value.sumOf { (it.first.hargaRupiah ?: 0) * it.second }

    val cartItemCount: Int
        get() = _cartItems.value.sumOf { it.second }

    fun createOrder(onSuccess: () -> Unit = {}) {
        if (_isLoading.value) return // Prevent double submission while request is in flight
        val mesaInt = _noMeja.value.toIntOrNull() ?: 5
        val items = _cartItems.value.map {
            OrderItem(
                kodeMakanan = it.first.kodeMakanan ?: "",
                jumlah = it.second
            )
        }
        if (items.isEmpty()) return

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.createPesanan(mesaInt, items)
            result.onSuccess {
                clearCart()
                _orderSuccess.value = true
                fetchOrders()
                onSuccess()
            }.onFailure { e ->
                _errorMessage.value = formatHttpErrorMessage(e, "Gagal membuat pesanan")
            }
            _isLoading.value = false
        }
    }

    fun resetOrderSuccess() {
        _orderSuccess.value = false
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun fetchOrders() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.getPesananList()
            result.onSuccess { orders ->
                _orderList.value = orders
            }.onFailure { e ->
                _errorMessage.value = formatHttpErrorMessage(e, "Gagal memuat riwayat pesanan")
            }
            _isLoading.value = false
        }
    }

    fun fetchOrderDetail(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.getPesananById(id)
            result.onSuccess { order ->
                _selectedOrder.value = order
            }.onFailure { e ->
                _errorMessage.value = formatHttpErrorMessage(e, "Gagal memuat detail pesanan")
            }
            _isLoading.value = false
        }
    }

    fun updateOrderStatus(id: String, status: String, onComplete: () -> Unit = {}) {
        if (_isLoading.value) return
        val targetStatus = status.trim().lowercase()
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.updateStatus(id, targetStatus)
            result.onSuccess {
                fetchOrderDetail(id)
                fetchOrders()
                onComplete()
            }.onFailure { e ->
                _errorMessage.value = formatHttpErrorMessage(e, "Gagal memperbarui status pesanan")
            }
            _isLoading.value = false
        }
    }

    private fun formatHttpErrorMessage(e: Throwable, defaultMsg: String): String {
        if (e is HttpException) {
            try {
                val errorBody = e.response()?.errorBody()?.string()
                if (!errorBody.isNullOrEmpty()) {
                    val json = JSONObject(errorBody)
                    if (json.has("pesan")) {
                        return "Gagal (${e.code()}): ${json.getString("pesan")}"
                    }
                    if (json.has("message")) {
                        return "Gagal (${e.code()}): ${json.getString("message")}"
                    }
                }
            } catch (ignored: Exception) { }
            return "Gagal (HTTP ${e.code()}): ${e.message()}"
        }
        return e.localizedMessage ?: defaultMsg
    }
}
