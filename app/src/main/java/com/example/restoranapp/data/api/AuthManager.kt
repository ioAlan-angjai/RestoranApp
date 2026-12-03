package com.example.restoranapp.data.api

import android.content.Context
import android.content.SharedPreferences
import okhttp3.Credentials
import okhttp3.Interceptor
import okhttp3.Response

object AuthManager {
    private const val PREF_NAME = "restoran_app_auth"
    private const val KEY_USERNAME = "username"
    private const val KEY_PASSWORD = "password"

    private var sharedPreferences: SharedPreferences? = null

    // Default test account credentials as per lecturer guide
    var username: String = "admin"
        private set
    var password: String = "admin123"
        private set

    fun init(context: Context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        username = sharedPreferences?.getString(KEY_USERNAME, "admin") ?: "admin"
        password = sharedPreferences?.getString(KEY_PASSWORD, "admin123") ?: "admin123"
    }

    fun saveCredentials(user: String, pass: String) {
        username = user.trim()
        password = pass.trim()
        sharedPreferences?.edit()?.apply {
            putString(KEY_USERNAME, username)
            putString(KEY_PASSWORD, password)
            apply()
        }
    }

    val basicAuthHeader: String
        get() = Credentials.basic(username, password)
}

class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val requestWithAuth = originalRequest.newBuilder()
            .header("Authorization", AuthManager.basicAuthHeader)
            .build()
        return chain.proceed(requestWithAuth)
    }
}
