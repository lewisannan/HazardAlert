package com.lewis.hazardalert.api

import com.lewis.hazardalert.models.*
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

interface ApiService {
    @POST("users/register")
    suspend fun registerUser(@Body req: RegisterRequest): Response<RegisterResponse>

    @POST("alerts/dispatch")
    suspend fun dispatchAlert(@Body req: AlertRequest): Response<AlertResponse>

    @GET("location/reverse-geocode")
    suspend fun reverseGeocode(@Query("lat") lat: Double, @Query("lng") lng: Double): Response<Map<String, String>>
}

object RetrofitClient {
    @Volatile private var instance: ApiService? = null

    fun getInstance(baseUrl: String = "https://your-hazardalert-api.com/api/v1/"): ApiService =
        instance ?: synchronized(this) {
            val client = OkHttpClient.Builder()
                .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
                .addInterceptor { chain ->
                    chain.proceed(chain.request().newBuilder()
                        .addHeader("Content-Type", "application/json")
                        .addHeader("X-App-Version", "1.0.0")
                        .build())
                }
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()

            Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
                .also { instance = it }
        }
}
