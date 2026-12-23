package com.example.data.remote

import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface LiturgiaApiService {

    /**
     * Public REST feed serving Brazilian Catholic Daily Liturgy structured as JSON.
     * Supports querying a specific civil date via dia, mes, and ano query params.
     */
    @GET("v2/")
    suspend fun buscarLiturgia(
        @Query("dia") dia: Int,
        @Query("mes") mes: Int,
        @Query("ano") ano: Int
    ): Response<ResponseBody>
}

object NetworkModule {
    private const val BASE_URL = "https://liturgia.up.railway.app/"

    private val loggingInterceptor: HttpLoggingInterceptor by lazy {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    val apiService: LiturgiaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .build()
            .create(LiturgiaApiService::class.java)
    }
}
