package com.example.smartvolt.model.repository

import com.example.smartvolt.model.domain.*
import com.example.smartvolt.model.remote.FormularioFaenaApi
import com.example.smartvolt.model.remote.RetrofitAdmin
import com.example.smartvolt.model.remote.SesionAutenticada
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/** Repositorio administrativo conectado a los contratos reales de Spring Boot. */
class AdminRepositoryRemote : AdminRepository {
    private val api = RetrofitAdmin.adminApi

    private fun sesion() = SesionAutenticada.actual
        ?: throw IOException("La sesión expiró. Inicia sesión nuevamente.")

    private fun idNumerico(id: String, prefijo: String? = null): Long {
        val limpio = if (prefijo != null) id.removePrefix(prefijo) else id
        return limpio.toLongOrNull()
            ?: throw IllegalArgumentException("El identificador recibido no tiene un formato válido.")
    }

    private suspend fun <T> opcional(bloque: suspend () -> T): T? =
        try {
            bloque()
        } catch (e: HttpException) {
            if (e.code() == 404) null else throw e
        }

    private fun verificar(response: Response<Unit>, titulo: String) {
        if (response.isSuccessful) return
        val cuerpo = response.errorBody()?.string().orEmpty()
        val mensaje = Regex("\"mensaje\"\\s*:\\s*\"([^\"]+)\"")
            .find(cuerpo)?.groupValues?.getOrNull(1)
            ?: cuerpo.takeIf(String::isNotBlank)
        when (response.code()) {
            401 -> throw ReglaNegocioException("Sesión expirada", "Inicia sesión nuevamente para continuar.")
            403 -> throw ReglaNegocioException("Acceso denegado", "Tu cuenta no tiene permisos para esta operación.")
            409, 422 -> throw ReglaNegocioException(
                titulo,
                mensaje ?: "La operación no se pudo completar."
            )
            in 400..499 -> throw ReglaNegocioException(
                titulo,
                mensaje ?: "El servidor rechazó la solicitud (HTTP ${response.code()})."
            )
            else -> throw HttpException(response)
        }
    }

    override suspend fun obtenerPerfil(): DatosAdmin {
        val adminId = sesion().trabajadorId
        return api.perfil(adminId)
    }

    override suspend fun obtenerResumenInicio(): ResumenInicioAdmin? =
        opcional { api.inicio(sesion().trabajadorId) }

    override suspend fun obtenerAsistenciaHoy(): AsistenciaDia? =
        opcional { api.asistenciaHoy(faenaId()) }

    override suspend fun obtenerDetalleTrabajador(idTrabajador: String): DetalleTrabajador? =
        opcional { api.detalleTrabajador(idNumerico(idTrabajador)) }

    override suspend fun obtenerHistorialMarcas(idTrabajador: String): HistorialMarcas? =
        opcional { api.historialMarcas(idNumerico(idTrabajador)) }

    override suspend fun obtenerUbicacionMarca(idMarca: String): UbicacionMarca? =
        opcional { api.ubicacionMarca(idMarca) }

    override suspend fun obtenerHorasExtra(periodo: String): ResumenHorasExtra? =
        opcional { api.horasExtra(faenaId(), periodo) }

    override suspend fun obtenerSolicitudes(): List<SolicitudCorreccion> = api.solicitudes()

    override suspend fun aprobarSolicitud(idSolicitud: String) {
        verificar(
            api.aprobar(idNumerico(idSolicitud, "SOL-"), sesion().nombre),
            "No se pudo aprobar"
        )
    }

    override suspend fun rechazarSolicitud(idSolicitud: String, motivo: String) {
        verificar(
            api.rechazar(idNumerico(idSolicitud, "SOL-"), motivo.trim(), sesion().nombre),
            "No se pudo rechazar"
        )
    }

    override suspend fun obtenerUsuarios(): List<UsuarioAdmin> = api.usuarios()

    override suspend fun obtenerUsuario(id: String): UsuarioAdmin? =
        opcional { api.usuario(idNumerico(id)) }

    override suspend fun crearUsuario(formulario: FormularioUsuario) {
        verificar(api.crearUsuario(formulario), "No se pudo crear el usuario")
    }

    override suspend fun actualizarUsuario(id: String, formulario: FormularioUsuario) {
        verificar(api.actualizarUsuario(idNumerico(id), formulario), "No se pudo actualizar el usuario")
    }

    override suspend fun desactivarUsuario(id: String) {
        verificar(api.cambiarEstadoUsuario(idNumerico(id), activo = false), "No se pudo desactivar el usuario")
    }

    override suspend fun obtenerFaenas(): List<FaenaAdmin> = api.faenas()

    override suspend fun obtenerFaena(id: String): FaenaAdmin? =
        opcional { api.faena(idNumerico(id, "F-")) }

    override suspend fun guardarFaena(id: String?, formulario: FormularioFaena) {
        val solicitud = FormularioFaenaApi(
            nombre = formulario.nombre.trim(),
            direccion = formulario.direccion.trim(),
            latCentro = formulario.latitud.toDoubleOrNull()
                ?: throw IllegalArgumentException("La latitud no es válida."),
            lonCentro = formulario.longitud.toDoubleOrNull()
                ?: throw IllegalArgumentException("La longitud no es válida."),
            radioMetros = formulario.radio.toDoubleOrNull()
                ?: throw IllegalArgumentException("El radio no es válido."),
            activa = true
        )
        val response = if (id == null) {
            api.crearFaena(solicitud)
        } else {
            api.actualizarFaena(idNumerico(id, "F-"), solicitud)
        }
        verificar(response, "No se pudo guardar la faena")
    }

    override suspend fun desactivarFaena(id: String) {
        verificar(
            api.cambiarEstadoFaena(idNumerico(id, "F-"), activa = false),
            "No se puede desactivar la faena"
        )
    }

    override suspend fun obtenerSupervisores(): List<String> =
        api.usuarios()
            .filter { it.rol == RolUsuario.SUPERVISOR && it.activo }
            .map { it.nombre }

    override suspend fun obtenerRemuneraciones(periodo: String): ResumenRemuneraciones? =
        opcional { api.remuneraciones(faenaId(), periodo) }

    override suspend fun obtenerAvisos(): List<AvisoAdmin> =
        api.avisos(faenaId())

    override suspend fun enviarAviso(formulario: FormularioAviso) {
        verificar(
            api.enviarAviso(formulario, sesion().nombre),
            "No se pudo enviar el aviso"
        )
    }

    private fun faenaId(): Long = sesion().faenaId
        ?: throw IOException("La sesión no contiene una faena asignada.")
}
