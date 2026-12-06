package com.example.smartvolt.model.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET

interface HealthApi {
    @GET("/")
    suspend fun despertarServidor(): Response<ResponseBody>

    @GET("actuator/health")
    suspend fun comprobarDisponibilidad(): Response<ResponseBody>
}
