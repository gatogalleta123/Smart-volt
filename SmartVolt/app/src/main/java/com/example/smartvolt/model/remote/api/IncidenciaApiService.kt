package com.example.smartvolt.model.remote.api

import com.example.smartvolt.model.remote.dto.IncidenciaResponse
import com.example.smartvolt.model.remote.dto.ResolverIncidenciaRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.PUT
import retrofit2.http.Query

interface IncidenciaApiService {

    @GET("api/v1/incidencias/faena/{faenaId}")
    suspend fun obtenerPorFaena(
        @Path("faenaId") faenaId: Long,
        @Query("estado") estado: String? = null
    ): Response<List<IncidenciaResponse>>

    @PUT("api/v1/incidencias/{id}/resolver")
    suspend fun resolverIncidencia(
        @Path("id") id: Long,
        @Body request: ResolverIncidenciaRequest
    ): Response<IncidenciaResponse>
}
