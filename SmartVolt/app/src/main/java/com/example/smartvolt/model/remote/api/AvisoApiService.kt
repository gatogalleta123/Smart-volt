package com.example.smartvolt.model.remote.api

import com.example.smartvolt.model.remote.dto.AvisoResponse
import com.example.smartvolt.model.remote.dto.CrearAvisoRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface AvisoApiService {

    @GET("api/v1/avisos/faena/{faenaId}")
    suspend fun obtenerAvisosPorFaena(
        @Path("faenaId") faenaId: Long
    ): Response<List<AvisoResponse>>

    @POST("api/v1/avisos")
    suspend fun crearAviso(
        @Body request: CrearAvisoRequest
    ): Response<AvisoResponse>
}
