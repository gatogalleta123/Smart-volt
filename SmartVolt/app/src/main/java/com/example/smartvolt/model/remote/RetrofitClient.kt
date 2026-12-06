package com.example.smartvolt.model.remote

import com.example.smartvolt.BuildConfig
import com.example.smartvolt.model.remote.api.AsistenciaApiService
import com.example.smartvolt.model.remote.api.AvisoApiService
import com.example.smartvolt.model.remote.api.IncidenciaApiService
import com.example.smartvolt.model.remote.api.SupervisorApiService
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Cliente Retrofit centralizado para la aplicación SmartVolt.
 * Comparte la URL base y el interceptor de autorización JWT entre todas las APIs REST.
 */
object RetrofitClient {

    val URL_BASE: String get() = BuildConfig.SMARTVOLT_API_BASE_URL

    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val requestBuilder = originalRequest.newBuilder()

        // No adjuntar token en el endpoint público de inicio de sesión
        val esRutaPublica = originalRequest.url().encodedPath().endsWith("/api/v1/auth/login")

        if (!esRutaPublica) {
            SesionAutenticada.actual?.let { sesion ->
                val token = sesion.accessToken?.trim()?.takeIf(String::isNotEmpty)
                if (token != null) {
                    val tipoToken = sesion.tokenType.trim().ifBlank { "Bearer" }
                    requestBuilder.header("Authorization", "$tipoToken $token")
                }
            }
        }

        chain.proceed(requestBuilder.build())
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    val clienteRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Servicios API expuestos
    val authApi: AuthApi by lazy { clienteRetrofit.create(AuthApi::class.java) }
    val asistenciaApi: AsistenciaApiService by lazy { clienteRetrofit.create(AsistenciaApiService::class.java) }
    val adminApi: AdminApi by lazy { clienteRetrofit.create(AdminApi::class.java) }
    val supervisorApi: SupervisorApiService by lazy { clienteRetrofit.create(SupervisorApiService::class.java) }
    val incidenciaApi: IncidenciaApiService by lazy { clienteRetrofit.create(IncidenciaApiService::class.java) }
    val avisoApi: AvisoApiService by lazy { clienteRetrofit.create(AvisoApiService::class.java) }
    val healthApi: HealthApi by lazy { clienteRetrofit.create(HealthApi::class.java) }
}
