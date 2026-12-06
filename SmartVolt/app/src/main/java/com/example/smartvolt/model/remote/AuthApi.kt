package com.example.smartvolt.model.remote

import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequestApi(val correo: String, val password: String)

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
    val expiresInSeconds: Long
)

interface AuthApi {
    @POST("api/v1/auth/login")
    suspend fun iniciarSesion(@Body solicitud: LoginRequestApi): LoginResponseApi
}
