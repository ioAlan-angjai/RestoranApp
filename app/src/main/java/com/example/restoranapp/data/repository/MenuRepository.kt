package com.example.restoranapp.data.repository

import com.example.restoranapp.data.api.ApiService
import com.example.restoranapp.data.model.Menu

class MenuRepository(private val apiService: ApiService) {
    suspend fun getMenu(): Result<List<Menu>> {
        return try {
            val response = apiService.getMenu()
            Result.success(response.data ?: emptyList())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createMenu(menu: Menu): Result<Boolean> {
        return try {
            val response = apiService.createMenu(menu)
            if (response.status == true || response.message != null) {
                Result.success(true)
            } else {
                Result.failure(Exception(response.message ?: "Gagal menambahkan menu"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateMenu(menu: Menu): Result<Boolean> {
        return try {
            val response = apiService.updateMenu(menu)
            if (response.status == true || response.message != null) {
                Result.success(true)
            } else {
                Result.failure(Exception(response.message ?: "Gagal memperbarui menu"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMenu(kodeMakanan: String): Result<Boolean> {
        return try {
            val response = apiService.deleteMenu(kodeMakanan)
            if (response.status == true || response.message != null) {
                Result.success(true)
            } else {
                Result.failure(Exception(response.message ?: "Gagal menghapus menu"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
