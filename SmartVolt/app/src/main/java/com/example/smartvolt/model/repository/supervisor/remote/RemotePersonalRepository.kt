package com.example.smartvolt.model.repository.supervisor.remote

import com.example.smartvolt.model.domain.EstadoPresencia
import com.example.smartvolt.model.domain.MarcaPersonal
import com.example.smartvolt.model.domain.TrabajadorFaena
import com.example.smartvolt.model.remote.RetrofitClient
import com.example.smartvolt.model.remote.SesionAutenticada
import com.example.smartvolt.model.remote.api.SupervisorApiService
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.model.repository.supervisor.PersonalRepository
import java.io.IOException

class RemotePersonalRepository(
    private val api: SupervisorApiService = RetrofitClient.supervisorApi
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

    override suspend fun obtenerMarcasDeTrabajador(id: String): List<MarcaPersonal> = emptyList()
}
