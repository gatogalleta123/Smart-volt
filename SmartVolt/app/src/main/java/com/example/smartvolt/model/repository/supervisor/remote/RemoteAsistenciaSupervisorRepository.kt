package com.example.smartvolt.model.repository.supervisor.remote

import com.example.smartvolt.model.domain.EstadoDiaAsistencia
import com.example.smartvolt.model.domain.EstadoMarca
import com.example.smartvolt.model.domain.MarcaPersonal
import com.example.smartvolt.model.domain.RegistroMarca
import com.example.smartvolt.model.domain.ResumenAsistencia
import com.example.smartvolt.model.domain.ResumenPeriodo
import com.example.smartvolt.model.remote.RetrofitClient
import com.example.smartvolt.model.remote.SesionAutenticada
import com.example.smartvolt.model.remote.api.AsistenciaApiService
import com.example.smartvolt.model.remote.api.SupervisorApiService
import com.example.smartvolt.model.remote.dto.MarcaAsistenciaResponse
import com.example.smartvolt.model.remote.dto.TrabajadorFaenaResponse
import com.example.smartvolt.model.repository.supervisor.AsistenciaSupervisorRepository
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import retrofit2.Response
import java.io.IOException
import java.time.DateTimeException
import java.time.LocalDate

class RemoteAsistenciaSupervisorRepository(
    private val supervisorApi: SupervisorApiService = RetrofitClient.supervisorApi,
    private val asistenciaApi: AsistenciaApiService = RetrofitClient.asistenciaApi
) : AsistenciaSupervisorRepository {

    private data class DatosAsistencia(
        val personal: List<TrabajadorFaenaResponse>,
        val marcas: List<MarcaPersonal>
    )

    private fun faenaId(): Long = SesionAutenticada.actual?.faenaId
        ?: throw ErrorDeDatosException("La sesión activa no contiene una faena asignada.")

    override suspend fun obtenerResumenDelDia(fechaIso: String): ResumenAsistencia {
        parseDate(fechaIso)
        return try {
            if (fechaIso == LocalDate.now().toString()) {
                val response = supervisorApi.obtenerResumenDia(faenaId())
                val body = bodyOrThrow(response, "No se pudo obtener el resumen diario")
                ResumenAsistencia(
                    asignados = body.totalAsignados,
                    presentes = body.presentes,
                    faltantes = body.faltantes,
                    porRevisar = body.porRevisar
                )
            } else {
                val datos = cargarDatosAsistencia(fechaIso, fechaIso)
                val presentes = datos.marcas.map { it.trabajadorId }.toSet().size
                ResumenAsistencia(
                    asignados = datos.personal.size,
                    presentes = presentes,
                    faltantes = (datos.personal.size - presentes).coerceAtLeast(0),
                    porRevisar = datos.marcas.asSequence()
                        .filter { it.marca.estado == EstadoMarca.PENDIENTE }
                        .map { it.trabajadorId }
                        .toSet()
                        .size
                )
            }
        } catch (e: IOException) {
            throw ErrorDeDatosException("Sin conexión para obtener el resumen de asistencia.", e)
        }
    }

    override suspend fun guardarRegistroDelDia(fechaIso: String) {
        throw ErrorDeDatosException(
            "El servidor todavía no ofrece un endpoint para guardar el registro diario."
        )
    }

    override suspend fun obtenerResumenPeriodo(
        desdeIso: String,
        hastaIso: String
    ): ResumenPeriodo {
        val desde = parseDate(desdeIso)
        val hasta = parseDate(hastaIso)
        if (desde.isAfter(hasta)) {
            throw ErrorDeDatosException("El inicio del período no puede ser posterior al término.")
        }

        return try {
            val datos = cargarDatosAsistencia(desdeIso, hastaIso)
            val personalActual = datos.personal.size
            var asistidos = 0
            var ausentes = 0
            var fecha = desde
            val hoy = LocalDate.now()

            while (!fecha.isAfter(hasta) && !fecha.isAfter(hoy)) {
                if (esDiaLaboral(fecha)) {
                    val presentes = datos.marcas.asSequence()
                        .filter { it.fechaIso == fecha.toString() }
                        .map { it.trabajadorId }
                        .toSet()
                        .size
                        .coerceAtMost(personalActual)
                    asistidos += presentes
                    ausentes += (personalActual - presentes).coerceAtLeast(0)
                }
                fecha = fecha.plusDays(1)
            }

            ResumenPeriodo(desdeIso, hastaIso, asistidos, ausentes)
        } catch (e: IOException) {
            throw ErrorDeDatosException("Sin conexión para consultar el historial de asistencia.", e)
        }
    }

    override suspend fun obtenerEstadosCalendario(
        anio: Int,
        mes: Int
    ): Map<Int, EstadoDiaAsistencia> {
        if (mes !in 0..11) throw ErrorDeDatosException("El mes debe estar entre 0 y 11.")
        val primero = try {
            LocalDate.of(anio, mes + 1, 1)
        } catch (e: DateTimeException) {
            throw ErrorDeDatosException("El año del calendario no es válido.", e)
        }
        val ultimo = primero.withDayOfMonth(primero.lengthOfMonth())
        val hoy = LocalDate.now()

        return try {
            val datos = cargarDatosAsistencia(primero.toString(), ultimo.toString())
            (1..primero.lengthOfMonth()).mapNotNull { dia ->
                val fecha = primero.withDayOfMonth(dia)
                val estado = when {
                    fecha.isAfter(hoy) -> null
                    fecha == hoy -> EstadoDiaAsistencia.HOY
                    !esDiaLaboral(fecha) -> EstadoDiaAsistencia.NO_LABORAL
                    datos.marcas.any { it.fechaIso == fecha.toString() } ->
                        EstadoDiaAsistencia.ASISTIDO
                    else -> EstadoDiaAsistencia.AUSENTE
                }
                estado?.let { dia to it }
            }.toMap()
        } catch (e: IOException) {
            throw ErrorDeDatosException("Sin conexión para consultar el calendario de asistencia.", e)
        }
    }

    override suspend fun obtenerMarcasDelDia(fechaIso: String): List<MarcaPersonal> {
        parseDate(fechaIso)
        return try {
            cargarDatosAsistencia(fechaIso, fechaIso).marcas
        } catch (e: IOException) {
            throw ErrorDeDatosException("Sin conexión para consultar las marcas del día.", e)
        }
    }

    private suspend fun cargarDatosAsistencia(
        desdeIso: String,
        hastaIso: String
    ): DatosAsistencia {
        val personalResponse = supervisorApi.obtenerPersonalFaena(faenaId())
        val personal = bodyOrThrow(
            personalResponse,
            "No se pudo obtener el personal de la faena"
        ).orEmpty()
        val nombres = personal.associate { it.id.toString() to it.nombreCompleto }

        val marcas = coroutineScope {
            personal.map { trabajador ->
                async {
                    val response = asistenciaApi.obtenerMarcasPorTrabajador(trabajador.id)
                    bodyOrThrow(
                        response,
                        "No se pudieron obtener las marcas del trabajador ${trabajador.id}"
                    ).orEmpty()
                        .asSequence()
                        .filter { it.fechaHora.substringBefore('T') in desdeIso..hastaIso }
                        .map { it.toDomain(nombres[it.trabajadorId.toString()]) }
                        .toList()
                }
            }.awaitAll().flatten()
        }

        return DatosAsistencia(personal, marcas)
    }

    private fun MarcaAsistenciaResponse.toDomain(nombreFallback: String?): MarcaPersonal {
        val fecha = try {
            LocalDate.parse(fechaHora.substringBefore('T')).toString()
        } catch (e: DateTimeException) {
            throw ErrorDeDatosException("El servidor devolvió una fecha de marca no válida.", e)
        }
        val hora = fechaHora.substringAfter('T', "").take(5)
        if (hora.length != 5) {
            throw ErrorDeDatosException("El servidor devolvió una hora de marca no válida.")
        }

        return MarcaPersonal(
            trabajadorId = trabajadorId.toString(),
            trabajadorNombre = nombreTrabajador ?: nombreFallback.orEmpty(),
            fechaIso = fecha,
            marca = RegistroMarca(
                id = id,
                tipo = tipo,
                hora = hora,
                fecha = fecha,
                ubicacionFaena = ubicacionFaena,
                estado = estado
            ),
            latitud = latitud,
            longitud = longitud
        )
    }

    private fun parseDate(fechaIso: String): LocalDate = try {
        LocalDate.parse(fechaIso)
    } catch (e: DateTimeException) {
        throw ErrorDeDatosException("La fecha '$fechaIso' no tiene el formato yyyy-MM-dd.", e)
    }

    private fun esDiaLaboral(fecha: LocalDate): Boolean =
        fecha.dayOfWeek.value in 1..5

    private fun <T> bodyOrThrow(response: Response<T>, mensaje: String): T =
        if (!response.isSuccessful) {
            throw ErrorDeDatosException("$mensaje (HTTP ${response.code()}).")
        } else {
            response.body() ?: throw ErrorDeDatosException("$mensaje: respuesta vacía.")
        }
}
