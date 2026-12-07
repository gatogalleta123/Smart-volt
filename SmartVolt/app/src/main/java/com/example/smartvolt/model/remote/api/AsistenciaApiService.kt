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

    // 1. Enviar una marca individual (la identidad sale del JWT)
    @POST("api/v1/asistencia/marcas")
    suspend fun registrarMarca(
        @Body request: RegistrarMarcaRequest
    ): Response<MarcaAsistenciaResponse>

    // 2. Sincronizar un lote de marcas acumuladas en modo offline
    @POST("api/v1/asistencia/marcas/sincronizar-lote")
    suspend fun sincronizarLote(
        @Body solicitudes: List<RegistrarMarcaRequest>
    ): Response<List<MarcaAsistenciaResponse>>

    // 3. Mis marcas (identidad del JWT, sin id en la URL)
    @GET("api/v1/asistencia/marcas/mias")
    suspend fun obtenerMisMarcas(): Response<List<MarcaAsistenciaResponse>>

    // 4. Mis marcas de un mes (sin parámetros = mes actual en hora de Chile)
    @GET("api/v1/asistencia/marcas/mias/mes")
    suspend fun obtenerMisMarcasDelMes(
        @Query("anio") anio: Int? = null,
        @Query("mes") mes: Int? = null
    ): Response<List<MarcaAsistenciaResponse>>

    // 5. Historial de un trabajador (supervisor de su faena o administrador)
    @GET("api/v1/asistencia/marcas/trabajador/{trabajadorId}")
    suspend fun obtenerMarcasPorTrabajador(
        @Path("trabajadorId") trabajadorId: Long
    ): Response<List<MarcaAsistenciaResponse>>

    // 6. Marcas de un trabajador por mes (sin parámetros = mes actual)
    @GET("api/v1/asistencia/marcas/trabajador/{trabajadorId}/mes")
    suspend fun obtenerMarcasDelMes(
        @Path("trabajadorId") trabajadorId: Long,
        @Query("anio") anio: Int? = null,
        @Query("mes") mes: Int? = null
    ): Response<List<MarcaAsistenciaResponse>>

}