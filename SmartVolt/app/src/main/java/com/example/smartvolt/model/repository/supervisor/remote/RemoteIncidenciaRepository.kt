package com.example.smartvolt.model.repository.supervisor.remote

import com.example.smartvolt.model.domain.Incidencia
import com.example.smartvolt.model.domain.TipoIncidencia
import com.example.smartvolt.model.domain.TipoMarca
import com.example.smartvolt.model.remote.RetrofitClient
import com.example.smartvolt.model.remote.SesionAutenticada
import com.example.smartvolt.model.remote.api.IncidenciaApiService
import com.example.smartvolt.model.remote.dto.ResolverIncidenciaRequest
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.model.repository.supervisor.IncidenciaRepository
import java.io.IOException

class RemoteIncidenciaRepository(
    private val api: IncidenciaApiService = RetrofitClient.incidenciaApi
) : IncidenciaRepository {

    private fun faenaId(): Long = SesionAutenticada.actual?.faenaId
        ?: throw ErrorDeDatosException("La sesión activa no contiene una faena asignada.")

    override suspend fun obtenerPendientes(): List<Incidencia> {
        return try {
            val resp = api.obtenerPorFaena(faenaId(), estado = "PENDIENTE")
            if (!resp.isSuccessful) throw ErrorDeDatosException("Error al cargar incidencias (HTTP ${resp.code()})")

            resp.body().orEmpty().map { dto ->
                val tipoEnum = runCatching { TipoIncidencia.valueOf(dto.tipo) }
                    .getOrDefault(TipoIncidencia.UBICACION_FUERA_PERIMETRO)

                val fechaHoraSplit = dto.creadoEn?.split("T")
                val fechaIso = fechaHoraSplit?.getOrNull(0) ?: java.time.LocalDate.now().toString()
                val hora = fechaHoraSplit?.getOrNull(1)?.take(5) ?: "--:--"

                Incidencia(
                    id = dto.id.toString(),
                    trabajadorId = dto.trabajadorId.toString(),
                    trabajadorNombre = dto.nombreTrabajador,
                    trabajadorCargo = "",
                    tipo = tipoEnum,
                    tipoMarca = TipoMarca.ENTRADA,
                    fechaIso = fechaIso,
                    hora = hora,
                    faena = "",
                    distanciaMetros = dto.distanciaMetros,
                    precisionMetros = dto.precisionMetros
                )
            }
        } catch (e: IOException) {
            throw ErrorDeDatosException("Sin conexión para consultar incidencias.", e)
        }
    }

    override suspend fun obtenerPorId(id: String): Incidencia? =
        obtenerPendientes().find { it.id == id }

    suspend fun resolverIncidencia(id: String, aprobada: Boolean, observaciones: String? = null) {
        val idNum = id.toLongOrNull() ?: return
        val estadoStr = if (aprobada) "APROBADA" else "RECHAZADA"
        try {
            val resp = api.resolverIncidencia(idNum, ResolverIncidenciaRequest(nuevoEstado = estadoStr, observaciones = observaciones))
            if (!resp.isSuccessful) throw ErrorDeDatosException("No se pudo resolver la incidencia.")
        } catch (e: IOException) {
            throw ErrorDeDatosException("Sin conexión con el servidor.", e)
        }
    }
}
