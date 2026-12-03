package com.example.smartvolt.model.remote.api

import com.example.smartvolt.model.remote.dto.MarcaAsistenciaResponse
import com.example.smartvolt.model.remote.dto.RegistrarMarcaRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface AsistenciaApiService {

    // 1. Enviar una marca individual al servidor
    @POST("api/v1/asistencia/marcas")
    suspend fun registrarMarca(
        @Body request: RegistrarMarcaRequest
    ): Response<MarcaAsistenciaResponse>

    // 2. Sincronizar un lote de marcas acumuladas en modo offline
    @POST("api/v1/asistencia/marcas/sincronizar-lote")
    suspend fun sincronizarLote(
        @Body solicitudes: List<RegistrarMarcaRequest>
    ): Response<List<MarcaAsistenciaResponse>>

    // 3. Obtener el historial completo del trabajador
    @GET("api/v1/asistencia/marcas/trabajador/{trabajadorId}")
    suspend fun obtenerMarcasPorTrabajador(
        @Path("trabajadorId") trabajadorId: Long
    ): Response<List<MarcaAsistenciaResponse>>

    // 4. Obtener marcas del mes
    @GET("api/v1/asistencia/marcas/trabajador/{trabajadorId}/mes")
    suspend fun obtenerMarcasDelMes(
        @Path("trabajadorId") trabajadorId: Long,
        @Query("anio") anio: Int = 2026,
        @Query("mes") mes: Int = 10
    ): Response<List<MarcaAsistenciaResponse>>
}