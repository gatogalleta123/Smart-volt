package com.example.smartvolt.model.remote.api

import com.example.smartvolt.model.remote.dto.ResumenAsistenciaResponse
import com.example.smartvolt.model.remote.dto.TrabajadorFaenaResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import com.example.smartvolt.model.remote.dto.MarcaAsistenciaResponse

interface SupervisorApiService {

    @GET("api/v1/supervisor/faena/{faenaId}/resumen-dia")
    suspend fun obtenerResumenDia(
        @Path("faenaId") faenaId: Long
    ): Response<ResumenAsistenciaResponse>

    @GET("api/v1/supervisor/faena/{faenaId}/personal")
    suspend fun obtenerPersonalFaena(
        @Path("faenaId") faenaId: Long
    ): Response<List<TrabajadorFaenaResponse>>

    @GET("api/v1/supervisor/faena/{faenaId}/marcas")
    suspend fun obtenerMarcasPorRango(
        @Path("faenaId") faenaId: Long,
        @Query("desde") desde: String,
        @Query("hasta") hasta: String
    ): Response<List<MarcaAsistenciaResponse>>
}


