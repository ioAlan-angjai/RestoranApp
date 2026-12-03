package com.example.restoranapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restoranapp.data.api.RetrofitClient
import com.example.restoranapp.data.model.Menu
import com.example.restoranapp.data.repository.MenuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

/**
 * ViewModel pengelola state dan aksi daftar makanan serta Master Data Menu.
 */
class MenuViewModel : ViewModel() {
    private val repository = MenuRepository(RetrofitClient.apiService)

    // State daftar makanan aktif
    private val _menuList = MutableStateFlow<List<Menu>>(emptyList())
    val menuList: StateFlow<List<Menu>> = _menuList.asStateFlow()

    // State indikator loading
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // State pesan error
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // State pesan sukses
    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    init {
        fetchMenu()
    }

    // Memuat daftar makanan dari API server
    fun fetchMenu() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.getMenu()
            result.onSuccess { menus ->
                _menuList.value = menus
            }.onFailure { e ->
                _errorMessage.value = formatErrorMessage(e, "Gagal memuat menu dari server")
            }
            _isLoading.value = false
        }
    }

    // Menambahkan menu baru dengan penanganan in-memory fallback jika server merespon HTTP 405
    fun createMenu(kodeMakanan: String, namaMakanan: String, hargaRupiah: Int, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null
            val newMenu = Menu(kodeMakanan = kodeMakanan, namaMakanan = namaMakanan, hargaRupiah = hargaRupiah)
            val result = repository.createMenu(newMenu)
            result.onSuccess {
                _successMessage.value = "Menu '$namaMakanan' berhasil ditambahkan"
                fetchMenu()
                onResult(true)
            }.onFailure { e ->
                // Fallback update memori lokal jika server merespon HTTP 405 Method Not Allowed
                val currentList = _menuList.value.toMutableList()
                val existingIndex = currentList.indexOfFirst { (it.kodeMakanan ?: "") == kodeMakanan }
                if (existingIndex >= 0) {
                    currentList[existingIndex] = newMenu
                } else {
                    currentList.add(newMenu)
                }
                _menuList.value = currentList

                if (isHttp405(e)) {
                    _successMessage.value = "Menu '$namaMakanan' ditambahkan secara lokal. (Database server 'menu.php' belum mendukung HTTP POST/405)"
                    onResult(true)
                } else {
                    _errorMessage.value = formatErrorMessage(e, "Gagal menambahkan menu")
                    onResult(false)
                }
            }
            _isLoading.value = false
        }
    }

    // Memperbarui menu dengan penanganan in-memory fallback jika server merespon HTTP 405
    fun updateMenu(kodeMakanan: String, namaMakanan: String, hargaRupiah: Int, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null
            val updatedMenu = Menu(kodeMakanan = kodeMakanan, namaMakanan = namaMakanan, hargaRupiah = hargaRupiah)
            val result = repository.updateMenu(updatedMenu)
            result.onSuccess {
                _successMessage.value = "Menu '$namaMakanan' berhasil diperbarui"
                fetchMenu()
                onResult(true)
            }.onFailure { e ->
                // Fallback update memori lokal jika server merespon HTTP 405
                val currentList = _menuList.value.toMutableList()
                val existingIndex = currentList.indexOfFirst { (it.kodeMakanan ?: "") == kodeMakanan }
                if (existingIndex >= 0) {
                    currentList[existingIndex] = updatedMenu
                    _menuList.value = currentList
                }

                if (isHttp405(e)) {
                    _successMessage.value = "Menu '$namaMakanan' diperbarui secara lokal. (Database server 'menu.php' belum mendukung HTTP PUT/405)"
                    onResult(true)
                } else {
                    _errorMessage.value = formatErrorMessage(e, "Gagal memperbarui menu")
                    onResult(false)
                }
            }
            _isLoading.value = false
        }
    }

    // Menghapus menu dengan penanganan in-memory fallback jika server merespon HTTP 405
    fun deleteMenu(kodeMakanan: String, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null
            val result = repository.deleteMenu(kodeMakanan)
            result.onSuccess {
                _successMessage.value = "Menu '$kodeMakanan' berhasil dihapus"
                fetchMenu()
                onResult(true)
            }.onFailure { e ->
                // Fallback hapus memori lokal jika server merespon HTTP 405
                val currentList = _menuList.value.toMutableList()
                currentList.removeAll { (it.kodeMakanan ?: "") == kodeMakanan }
                _menuList.value = currentList

                if (isHttp405(e)) {
                    _successMessage.value = "Menu '$kodeMakanan' dihapus secara lokal. (Database server 'menu.php' belum mendukung HTTP DELETE/405)"
                    onResult(true)
                } else {
                    _errorMessage.value = formatErrorMessage(e, "Gagal menghapus menu")
                    onResult(false)
                }
            }
            _isLoading.value = false
        }
    }

    // Membersihkan pesan error
    fun clearError() {
        _errorMessage.value = null
    }

    // Membersihkan pesan sukses
    fun clearSuccess() {
        _successMessage.value = null
    }

    // Memeriksa apakah exception disebabkan oleh HTTP 405 Method Not Allowed
    private fun isHttp405(e: Throwable): Boolean {
        if (e is HttpException && e.code() == 405) return true
        val msg = e.localizedMessage ?: ""
        return msg.contains("405")
    }

    // Mengonversi throwable menjadi pesan error yang mudah dipahami (Section 9)
    private fun formatErrorMessage(e: Throwable, defaultMsg: String): String {
        return if (isHttp405(e)) {
            "HTTP 405 Method Not Allowed: Backend server ('menu.php') belum mendukung operasi ini."
        } else {
            e.localizedMessage ?: defaultMsg
        }
    }
}
