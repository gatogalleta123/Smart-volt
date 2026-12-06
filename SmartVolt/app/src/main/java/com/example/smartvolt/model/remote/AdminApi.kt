package com.example.smartvolt.model.remote

import com.example.smartvolt.model.domain.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

data class FormularioFaenaApi(
    val nombre: String,
    val direccion: String,
    val latCentro: Double,
    val lonCentro: Double,
    val radioMetros: Double,
    val activa: Boolean
)

interface AdminApi {
    @GET("api/admin/perfil")
    suspend fun perfil(@Query("adminId") adminId: Long): DatosAdmin

    @GET("api/admin/inicio")
    suspend fun inicio(@Query("adminId") adminId: Long): ResumenInicioAdmin

    @GET("api/admin/asistencia/hoy")
    suspend fun asistenciaHoy(@Query("faenaId") faenaId: Long): AsistenciaDia

    @GET("api/admin/trabajadores/{id}/detalle")
    suspend fun detalleTrabajador(@Path("id") id: Long): DetalleTrabajador

    @GET("api/admin/trabajadores/{id}/historial-marcas")
    suspend fun historialMarcas(@Path("id") id: Long): HistorialMarcas

    @GET("api/admin/marcas/{id}/ubicacion")
    suspend fun ubicacionMarca(@Path("id") id: String): UbicacionMarca

    @GET("api/admin/horas-extra")
    suspend fun horasExtra(
        @Query("faenaId") faenaId: Long,
        @Query("periodo") periodo: String
    ): ResumenHorasExtra

    @GET("api/admin/solicitudes")
    suspend fun solicitudes(): List<SolicitudCorreccion>

    @POST("api/admin/solicitudes/{id}/aprobar")
    suspend fun aprobar(
        @Path("id") id: Long,
        @Query("resueltoPor") resueltoPor: String
    ): Response<Unit>

    @POST("api/admin/solicitudes/{id}/rechazar")
    suspend fun rechazar(
        @Path("id") id: Long,
        @Query("motivo") motivo: String,
        @Query("resueltoPor") resueltoPor: String
    ): Response<Unit>

    @GET("api/admin/usuarios")
    suspend fun usuarios(): List<UsuarioAdmin>

    @GET("api/admin/usuarios/{id}")
    suspend fun usuario(@Path("id") id: Long): UsuarioAdmin

    @POST("api/admin/usuarios")
    suspend fun crearUsuario(@Body formulario: FormularioUsuario): Response<Unit>

    @PUT("api/admin/usuarios/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: Long,
        @Body formulario: FormularioUsuario
    ): Response<Unit>

    @PUT("api/admin/usuarios/{id}/estado")
    suspend fun cambiarEstadoUsuario(
        @Path("id") id: Long,
        @Query("activo") activo: Boolean
    ): Response<Unit>

    @GET("api/admin/faenas")
    suspend fun faenas(): List<FaenaAdmin>

    @GET("api/admin/faenas/{id}")
    suspend fun faena(@Path("id") id: Long): FaenaAdmin

    @POST("api/admin/faenas")
    suspend fun crearFaena(@Body formulario: FormularioFaenaApi): Response<Unit>

    @PUT("api/admin/faenas/{id}")
    suspend fun actualizarFaena(
        @Path("id") id: Long,
        @Body formulario: FormularioFaenaApi
    ): Response<Unit>

    @PUT("api/admin/faenas/{id}/estado")
    suspend fun cambiarEstadoFaena(
        @Path("id") id: Long,
        @Query("activa") activa: Boolean
    ): Response<Unit>

    @GET("api/admin/remuneraciones")
    suspend fun remuneraciones(
        @Query("faenaId") faenaId: Long,
        @Query("periodo") periodo: String
    ): ResumenRemuneraciones

    @GET("api/admin/avisos")
    suspend fun avisos(@Query("faenaId") faenaId: Long): List<AvisoAdmin>

    @POST("api/admin/avisos")
    suspend fun enviarAviso(
        @Body formulario: FormularioAviso,
        @Query("autorNombre") autorNombre: String
    ): Response<Unit>
}
