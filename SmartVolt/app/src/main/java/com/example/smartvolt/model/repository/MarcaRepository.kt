package com.example.smartvolt.model.repository

import com.example.smartvolt.model.domain.EstadoMarca
import com.example.smartvolt.model.domain.RegistroMarca
import com.example.smartvolt.model.domain.TipoMarca
import com.example.smartvolt.model.local.dao.MarcaDao
import com.example.smartvolt.model.local.entity.MarcaEntity
import com.example.smartvolt.model.local.entity.toEntity
import com.example.smartvolt.model.local.entity.toModel
import com.example.smartvolt.model.remote.RetrofitClient
import com.example.smartvolt.model.remote.api.AsistenciaApiService
import com.example.smartvolt.model.remote.dto.RegistrarMarcaRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * @param haySesion indica si hay una sesión activa (la identidad la pone el servidor desde el JWT).
 * @param api inyectable para poder probar el repositorio con un doble de prueba.
 */
class MarcaRepository(
    private val dao: MarcaDao,
    private val haySesion: suspend () -> Boolean,
    private val api: AsistenciaApiService = RetrofitClient.asistenciaApi
) {

    fun observarMarcas(): Flow<List<RegistroMarca>> =
        dao.observarTodas().map { lista -> lista.map(MarcaEntity::toModel) }

    /** Guarda la marca en la base de datos local (Room) como PENDIENTE. */
    suspend fun registrarMarcaLocal(
        tipo: TipoMarca,
        hora: String,
        fecha: String,
        ubicacionFaena: String
    ): RegistroMarca {
        val marca = RegistroMarca(
            id = UUID.randomUUID().toString(),
            tipo = tipo,
            hora = hora,
            fecha = fecha,
            ubicacionFaena = ubicacionFaena,
            estado = EstadoMarca.PENDIENTE
        )
        dao.insertar(marca.toEntity(sincronizada = false, creadoEn = System.currentTimeMillis()))
        return marca
    }

    /** Retorna el flujo de marcas del mes en curso (del 1 al último día del mes). */
    fun observarMarcasDelMes(): Flow<List<RegistroMarca>> {
        val inicio = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val fin = (inicio.clone() as Calendar).apply { add(Calendar.MONTH, 1) }

        return dao.observarEntre(inicio.timeInMillis, fin.timeInMillis)
            .map { lista -> lista.map(MarcaEntity::toModel) }
    }

    /**
     * Envía las marcas pendientes al backend con el ID del trabajador de la sesión
     * y las marca como sincronizadas. Devuelve cuántas se enviaron.
     * Sin sesión no envía nada. Si falla la red, la marca sigue pendiente para reintentar.
     */
    /**
     * Envía las marcas pendientes con el ID de la sesión. No lanza por fallos de red ni de
     * servidor: los informa en el resultado. Las marcas fallidas siguen pendientes en Room.
     */
    /**
     * Envía las marcas pendientes. No lanza por fallos de red ni de servidor: los informa en el
     * resultado. Las marcas fallidas siguen pendientes en Room.
     */
    suspend fun sincronizarPendientes(): ResultadoSincronizacion {
        if (!haySesion()) return ResultadoSincronizacion(sinSesion = true)
        val pendientes = dao.pendientesDeSincronizar()
        if (pendientes.isEmpty()) return ResultadoSincronizacion()

        val formatoFecha = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        var enviadas = 0
        var rechazadas = 0
        var ultimoCodigo: Int? = null

        for (entity in pendientes) {
            try {
                val respuesta = api.registrarMarca(
                    RegistrarMarcaRequest(
                        id = entity.id,
                        tipo = entity.tipo,
                        estado = EstadoMarca.PENDIENTE,
                        fechaHora = formatoFecha.format(Date(entity.creadoEn)),
                        ubicacionFaena = entity.ubicacionFaena
                    )
                )
                when {
                    respuesta.isSuccessful -> {
                        // El estado lo decide el servidor (geocerca, precisión, ubicación simulada)
                        val estadoServidor = respuesta.body()?.estado ?: EstadoMarca.PENDIENTE
                        dao.marcarComoSincronizada(entity.id, estadoServidor)
                        enviadas++
                    }
                    // La renovación automática ya falló: la sesión no es válida
                    respuesta.code() == 401 ->
                        return ResultadoSincronizacion(enviadas, rechazadas, 401, sinSesion = true)
                    else -> {
                        rechazadas++
                        ultimoCodigo = respuesta.code()
                    }
                }
            } catch (e: IOException) {
                // Sin red no tiene sentido seguir con el resto
                return ResultadoSincronizacion(enviadas, rechazadas, ultimoCodigo, sinConexion = true)
            }
        }
        return ResultadoSincronizacion(enviadas, rechazadas, ultimoCodigo)
    }
}