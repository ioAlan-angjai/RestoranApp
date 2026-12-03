package com.example.restoranapp.data.api

import android.content.Context
import android.content.SharedPreferences
import okhttp3.Credentials
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Pengelola kredensial akun uji & Basic Authentication untuk REST API Restoran.
 */
object AuthManager {
    private const val PREF_NAME = "restoran_app_auth"
    private const val KEY_USERNAME = "username"
    private const val KEY_PASSWORD = "password"

    private var sharedPreferences: SharedPreferences? = null

    // Kredensial default akun uji sesuai petunjuk dosen
    var username: String = "admin"
        private set
    var password: String = "admin123"
        private set

    // Inisialisasi SharedPreferences dan memuat kredensial akun uji
    fun init(context: Context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        username = sharedPreferences?.getString(KEY_USERNAME, "admin") ?: "admin"
        password = sharedPreferences?.getString(KEY_PASSWORD, "admin123") ?: "admin123"
    }

    // Menyimpan kredensial akun uji baru ke SharedPreferences
    fun saveCredentials(user: String, pass: String) {
        username = user.trim()
        password = pass.trim()
        sharedPreferences?.edit()?.apply {
            putString(KEY_USERNAME, username)
            putString(KEY_PASSWORD, password)
            apply()
        }
    }

    // Properti pembuat header Authorization Basic Base64
    val basicAuthHeader: String
        get() = Credentials.basic(username, password)
}

/**
 * Interceptor OkHttp untuk menyisipkan header Basic Auth pada setiap request HTTP.
 */
class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val requestWithAuth = originalRequest.newBuilder()
            .header("Authorization", AuthManager.basicAuthHeader)
            .build()
        return chain.proceed(requestWithAuth)
    }
}
