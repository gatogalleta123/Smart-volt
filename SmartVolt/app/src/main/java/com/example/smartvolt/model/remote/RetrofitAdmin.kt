package com.example.smartvolt.model.remote

import com.example.smartvolt.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitAdmin {
    val URL_API: String get() = BuildConfig.SMARTVOLT_API_BASE_URL

    private val retrofit: Retrofit by lazy {
        val auth = Interceptor { chain ->
            val originalRequest = chain.request()
            val request = originalRequest.newBuilder().apply {
                if (!originalRequest.url().encodedPath().endsWith("/api/v1/auth/login")) {
                    SesionAutenticada.actual?.let { sesion ->
                        val token = sesion.accessToken?.trim()?.takeIf(String::isNotEmpty)
                        if (token != null) {
                            val tipoToken = sesion.tokenType.trim().ifBlank { "Bearer" }
                            header("Authorization", "$tipoToken $token")
                        }
                    }
                }
            }.build()
            chain.proceed(request)
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(auth)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(URL_API)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val authApi: AuthApi by lazy { retrofit.create(AuthApi::class.java) }
    val adminApi: AdminApi by lazy { retrofit.create(AdminApi::class.java) }
}
