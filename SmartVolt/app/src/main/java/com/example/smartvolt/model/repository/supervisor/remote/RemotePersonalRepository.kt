package com.example.smartvolt.model.repository.supervisor.remote

import com.example.smartvolt.model.domain.EstadoPresencia
import com.example.smartvolt.model.domain.MarcaPersonal
import com.example.smartvolt.model.domain.RegistroMarca
import com.example.smartvolt.model.domain.TrabajadorFaena
import com.example.smartvolt.model.remote.RetrofitClient
import com.example.smartvolt.model.remote.SesionAutenticada
import com.example.smartvolt.model.remote.api.AsistenciaApiService
import com.example.smartvolt.model.remote.api.SupervisorApiService
import com.example.smartvolt.model.remote.dto.MarcaAsistenciaResponse
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.model.repository.supervisor.PersonalRepository
import java.io.IOException
import java.time.DateTimeException
import java.time.LocalDate

class RemotePersonalRepository(
    private val api: SupervisorApiService = RetrofitClient.supervisorApi,
    private val asistenciaApi: AsistenciaApiService = RetrofitClient.asistenciaApi
) : PersonalRepository {

    private fun faenaId(): Long = SesionAutenticada.actual?.faenaId
        ?: throw ErrorDeDatosException("La sesión activa no contiene una faena asignada.")

    override suspend fun obtenerPersonal(): List<TrabajadorFaena> {
        val fid = faenaId()
        return try {
            val resp = api.obtenerPersonalFaena(fid)
            if (!resp.isSuccessful) throw ErrorDeDatosException("Error del servidor (HTTP ${resp.code()})")
            resp.body().orEmpty().map { dto ->
                TrabajadorFaena(
                    id = dto.id.toString(),
                    nombre = dto.nombreCompleto,
                    cargo = dto.cargo,
                    faenaId = fid.toString(),
                    horaEntrada = dto.horaEntrada?.takeIf { it != "--:--" },
                    horaSalida = dto.horaSalida?.takeIf { it != "--:--" },
                    presencia = if (dto.estadoHoy == "PRESENTE") EstadoPresencia.PRESENTE else EstadoPresencia.FALTANTE,
                    requiereRevision = dto.requiereRevision ?: false
                )
            }
        } catch (e: IOException) {
            throw ErrorDeDatosException("Sin conexión con el servidor.", e)
        }
    }

    override suspend fun obtenerTrabajador(id: String): TrabajadorFaena? =
        obtenerPersonal().find { it.id == id }

    override suspend fun obtenerMarcasDeTrabajador(id: String): List<MarcaPersonal> {
        val trabajadorId = id.toLongOrNull()
            ?: throw ErrorDeDatosException("El identificador del trabajador no es válido.")

        return try {
            val respuesta = asistenciaApi.obtenerMarcasPorTrabajador(trabajadorId)
            if (!respuesta.isSuccessful) {
                throw ErrorDeDatosException(
                    "No se pudo cargar el historial del trabajador (HTTP ${respuesta.code()})."
                )
            }
            respuesta.body().orEmpty()
                .map { it.aMarcaPersonal() } // FIX: lambda en vez de MarcaAsistenciaResponse::aMarcaPersonal
                .sortedWith(
                    compareByDescending<MarcaPersonal> { it.fechaIso }
                        .thenByDescending { it.marca.hora }
                )
        } catch (e: IOException) {
            throw ErrorDeDatosException("Sin conexión para cargar el historial del trabajador.", e)
        }
    }

    private fun MarcaAsistenciaResponse.aMarcaPersonal(): MarcaPersonal {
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
            trabajadorNombre = nombreTrabajador.orEmpty(),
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
}