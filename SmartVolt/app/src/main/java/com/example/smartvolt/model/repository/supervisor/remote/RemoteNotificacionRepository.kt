package com.example.smartvolt.model.repository.supervisor.remote

import com.example.smartvolt.model.domain.CategoriaNotificacion
import com.example.smartvolt.model.domain.Notificacion
import com.example.smartvolt.model.remote.RetrofitClient
import com.example.smartvolt.model.remote.SesionAutenticada
import com.example.smartvolt.model.remote.api.AvisoApiService
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.model.repository.supervisor.NotificacionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.IOException

class RemoteNotificacionRepository(
    private val api: AvisoApiService = RetrofitClient.avisoApi
) : NotificacionRepository {

    private fun faenaId(): Long = SesionAutenticada.actual?.faenaId ?: 1L

    override fun observarNotificaciones(): Flow<List<Notificacion>> = flow {
        try {
            val resp = api.obtenerAvisosPorFaena(faenaId())
            if (!resp.isSuccessful) throw ErrorDeDatosException("Error al consultar avisos.")
            val lista = resp.body().orEmpty().map { dto ->
                val catEnum = runCatching { CategoriaNotificacion.valueOf(dto.categoria) }
                    .getOrDefault(CategoriaNotificacion.ASISTENCIA)

                val fechaHoraSplit = dto.creadoEn?.split("T")
                val fechaIso = fechaHoraSplit?.getOrNull(0) ?: "2026-12-03"
                val hora = fechaHoraSplit?.getOrNull(1)?.take(5) ?: "08:00"

                Notificacion(
                    id = dto.id.toString(),
                    titulo = dto.titulo,
                    descripcion = "${dto.mensaje} (Autor: ${dto.autorNombre})",
                    categoria = catEnum,
                    fechaIso = fechaIso,
                    hora = hora,
                    leida = dto.leido ?: false
                )
            }
            emit(lista)
        } catch (e: IOException) {
            emit(emptyList())
        }
    }

    override suspend fun marcarComoLeida(id: String) {
        // La lectura persistente por usuario se completará en B8/A2
    }

    override suspend fun marcarTodasComoLeidas() {
        // La lectura persistente por usuario se completará en B8/A2
    }
}
