package com.example.restoranapp.data.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Singleton Client Retrofit untuk koneksi HTTP ke backend API Restoran.
 */
object RetrofitClient {
    // Base URL tunggal terpusat sesuai petunjuk dosen
    const val BASE_URL = "http://203.194.114.244/api_restoran/"

    // Interceptor logging request & response HTTP
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // OkHttpClient dengan penyisipan Basic Auth Interceptor & Logging
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor())
        .addInterceptor(loggingInterceptor)
        .build()

    // Instansiasi ApiService Retrofit dengan konverter Gson
    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
