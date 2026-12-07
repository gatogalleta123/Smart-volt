package com.example.smartvolt.model.remote

import com.example.smartvolt.BuildConfig
import com.example.smartvolt.model.remote.api.AsistenciaApiService
import com.example.smartvolt.model.remote.api.AvisoApiService
import com.example.smartvolt.model.remote.api.IncidenciaApiService
import com.example.smartvolt.model.remote.api.PerfilApiService
import com.example.smartvolt.model.remote.api.SupervisorApiService
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Cliente Retrofit centralizado. Dos clientes OkHttp:
 * - con sesión: adjunta el JWT y renueva ante un 401.
 * - sin sesión: solo para refresh y logout (evita bucles de 401).
 */
object RetrofitClient {

    val URL_BASE: String get() = BuildConfig.SMARTVOLT_API_BASE_URL

    // Render (plan gratuito) tarda ~1 min en despertar: los timeouts deben cubrirlo
    private const val TIMEOUT_CONEXION_S = 60L
    private const val TIMEOUT_LECTURA_S = 90L
    private const val TIMEOUT_ESCRITURA_S = 60L

    private val clienteBase: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_CONEXION_S, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_LECTURA_S, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_ESCRITURA_S, TimeUnit.SECONDS)
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        clienteBase.newBuilder()
            .addInterceptor(AutorizacionInterceptor())
            .authenticator(RenovadorTokenAuthenticator())
            .build()
    }

    private fun construirRetrofit(cliente: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val clienteRetrofit: Retrofit by lazy { construirRetrofit(okHttpClient) }
    private val retrofitSinSesion: Retrofit by lazy { construirRetrofit(clienteBase) }

    /** Solo para GestorSesion (refresh y logout). */
    val authApiSinSesion: AuthApi by lazy { retrofitSinSesion.create(AuthApi::class.java) }

    // Servicios API expuestos
    val authApi: AuthApi by lazy { clienteRetrofit.create(AuthApi::class.java) }
    val asistenciaApi: AsistenciaApiService by lazy { clienteRetrofit.create(AsistenciaApiService::class.java) }
    val adminApi: AdminApi by lazy { clienteRetrofit.create(AdminApi::class.java) }
    val supervisorApi: SupervisorApiService by lazy { clienteRetrofit.create(SupervisorApiService::class.java) }
    val incidenciaApi: IncidenciaApiService by lazy { clienteRetrofit.create(IncidenciaApiService::class.java) }
    val avisoApi: AvisoApiService by lazy { clienteRetrofit.create(AvisoApiService::class.java) }
    val perfilApi: PerfilApiService by lazy { clienteRetrofit.create(PerfilApiService::class.java) }
    val healthApi: HealthApi by lazy { clienteRetrofit.create(HealthApi::class.java) }
}
