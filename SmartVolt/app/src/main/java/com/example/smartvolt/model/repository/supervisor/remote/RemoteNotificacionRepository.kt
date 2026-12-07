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

    private fun faenaId(): Long = SesionAutenticada.actual?.faenaId
        ?: throw ErrorDeDatosException("La sesión activa no contiene una faena asignada.")

    override fun observarNotificaciones(): Flow<List<Notificacion>> = flow {
        try {
            val resp = api.obtenerAvisosPorFaena(faenaId())
            if (!resp.isSuccessful) throw ErrorDeDatosException("Error al consultar avisos.")
            val lista = resp.body().orEmpty().map { dto ->
                val catEnum = runCatching { CategoriaNotificacion.valueOf(dto.categoria) }
                    .getOrDefault(CategoriaNotificacion.ASISTENCIA)

                val fechaHoraSplit = dto.creadoEn?.split("T")
                val fechaIso = fechaHoraSplit?.getOrNull(0) ?: java.time.LocalDate.now().toString()
                val hora = fechaHoraSplit?.getOrNull(1)?.take(5) ?: "--:--"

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
        val avisoId = id.toLongOrNull()
            ?: throw ErrorDeDatosException("El identificador del aviso no es válido.")
        try {
            val respuesta = api.marcarLeido(avisoId)
            if (!respuesta.isSuccessful) {
                throw ErrorDeDatosException("No se pudo marcar el aviso como leído (HTTP ${respuesta.code()}).")
            }
        } catch (e: IOException) {
            throw ErrorDeDatosException("Sin conexión para actualizar el aviso.", e)
        }
    }

    override suspend fun marcarTodasComoLeidas() {
        try {
            val respuesta = api.marcarTodosLeidos(faenaId())
            if (!respuesta.isSuccessful) {
                throw ErrorDeDatosException("No se pudieron actualizar los avisos (HTTP ${respuesta.code()}).")
            }
        } catch (e: IOException) {
            throw ErrorDeDatosException("Sin conexión para actualizar los avisos.", e)
        }
    }
}
