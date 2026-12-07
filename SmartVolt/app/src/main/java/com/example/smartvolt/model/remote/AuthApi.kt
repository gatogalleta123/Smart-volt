package com.example.smartvolt.model.remote

import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

data class LoginRequestApi(val correo: String, val password: String)

data class RefreshTokenRequestApi(val refreshToken: String)

data class LoginResponseApi(
    val trabajadorId: Long,
    val nombre: String,
    val correo: String,
    val rol: String,
    val cargo: String,
    val faenaId: Long?,
    val faenaNombre: String?,
    val accessToken: String,
    val tokenType: String,
    val expiresInSeconds: Long,
    val refreshToken: String?,
    val refreshExpiresInSeconds: Long?
)

interface AuthApi {
    @POST("api/v1/auth/login")
    suspend fun iniciarSesion(@Body solicitud: LoginRequestApi): LoginResponseApi

    /** Bloqueante (Call) porque la invoca el Authenticator de OkHttp. */
    @POST("api/v1/auth/refresh")
    fun renovarSesion(@Body solicitud: RefreshTokenRequestApi): Call<LoginResponseApi>

    /** El Bearer se pasa a mano: la sesión local ya se borró cuando se llama. */
    @POST("api/v1/auth/logout")
    suspend fun cerrarSesion(
        @Header("Authorization") autorizacion: String?,
        @Body solicitud: RefreshTokenRequestApi
    ): Response<Unit>
}