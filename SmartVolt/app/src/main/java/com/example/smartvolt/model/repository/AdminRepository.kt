package com.example.smartvolt.model.repository

import com.example.smartvolt.model.domain.*

/** Error de regla de negocio (en Spring Boot: HTTP 409/422). Se muestra en un diálogo. */
class ReglaNegocioException(val titulo: String, mensaje: String) : Exception(mensaje)

/**
 * Contrato del repositorio del Administrador.
 * - Mock hoy (MockAdminRepository), Retrofit + Spring Boot mañana (AdminRepositoryRemote).
 * - Reglas: sin conexión => lanzar java.io.IOException; "no existe/no hay datos" => null o lista vacía.
 */
interface AdminRepository {
    suspend fun obtenerPerfil(): DatosAdmin
    suspend fun obtenerResumenInicio(): ResumenInicioAdmin?

    suspend fun obtenerAsistenciaHoy(): AsistenciaDia?
    suspend fun obtenerDetalleTrabajador(idTrabajador: String): DetalleTrabajador?
    suspend fun obtenerHistorialMarcas(idTrabajador: String): HistorialMarcas?
    suspend fun obtenerUbicacionMarca(idMarca: String): UbicacionMarca?
    suspend fun obtenerHorasExtra(periodo: String): ResumenHorasExtra?

    suspend fun obtenerSolicitudes(): List<SolicitudCorreccion>
    suspend fun aprobarSolicitud(idSolicitud: String)
    suspend fun rechazarSolicitud(idSolicitud: String, motivo: String)

    suspend fun obtenerUsuarios(): List<UsuarioAdmin>
    suspend fun obtenerUsuario(id: String): UsuarioAdmin?
    suspend fun crearUsuario(formulario: FormularioUsuario)
    suspend fun actualizarUsuario(id: String, formulario: FormularioUsuario)
    suspend fun desactivarUsuario(id: String)

    suspend fun obtenerFaenas(): List<FaenaAdmin>
    suspend fun obtenerFaena(id: String): FaenaAdmin?
    suspend fun guardarFaena(id: String?, formulario: FormularioFaena)
    suspend fun desactivarFaena(id: String)
    suspend fun obtenerSupervisores(): List<String>

    suspend fun obtenerRemuneraciones(periodo: String): ResumenRemuneraciones?

    suspend fun obtenerAvisos(): List<AvisoAdmin>
    suspend fun enviarAviso(formulario: FormularioAviso)
}
