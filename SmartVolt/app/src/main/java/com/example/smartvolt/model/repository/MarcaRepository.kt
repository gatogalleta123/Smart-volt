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
import com.example.smartvolt.model.remote.dto.MarcaAsistenciaResponse
import com.example.smartvolt.model.remote.dto.RegistrarMarcaRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.time.LocalDateTime
import java.time.DateTimeException
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.TimeZone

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
        ubicacionFaena: String,
        latitud: Double? = null,
        longitud: Double? = null,
        precisionMetros: Float? = null,
        esSimulada: Boolean = false
    ): RegistroMarca {
        val marca = RegistroMarca(
            id = UUID.randomUUID().toString(),
            tipo = tipo,
            hora = hora,
            fecha = fecha,
            ubicacionFaena = ubicacionFaena,
            estado = EstadoMarca.PENDIENTE
        )
        dao.insertar(
            marca.toEntity(sincronizada = false, creadoEn = System.currentTimeMillis()).copy(
                latitud = latitud,
                longitud = longitud,
                precisionMetros = precisionMetros,
                esSimulada = esSimulada
            )
        )
        return marca
    }

    /** Retorna el flujo de marcas del mes en curso (del 1 al último día del mes). */
    fun observarMarcasDelMes(): Flow<List<RegistroMarca>> {
        val inicio = Calendar.getInstance(TimeZone.getTimeZone(ZONA_CHILE), Locale.US).apply {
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
     * Envía las marcas pendientes. No lanza por fallos de red ni de servidor: los informa en el
     * resultado. Las marcas fallidas siguen pendientes en Room.
     */
    suspend fun sincronizarPendientes(): ResultadoSincronizacion {
        if (!haySesion()) return ResultadoSincronizacion(sinSesion = true)
        val pendientes = dao.pendientesDeSincronizar()
        if (pendientes.isEmpty()) return ResultadoSincronizacion()

        var enviadas = 0
        var rechazadas = 0
        var ultimoCodigo: Int? = null

        // Cuando hay acumulación offline, el endpoint transaccional conserva el orden y evita
        // que una sincronización parcial deje una secuencia de jornada inconsistente.
        if (pendientes.size > 1) {
            try {
                val respuesta = api.sincronizarLote(pendientes.map { it.aRequest() })
                when {
                    respuesta.isSuccessful -> {
                        val marcas = respuesta.body()
                            ?: return ResultadoSincronizacion(
                                rechazadas = pendientes.size, codigoHttp = respuesta.code(), respuestaInesperada = true
                            )
                        marcas.forEach { servidor -> dao.marcarComoSincronizada(servidor.id, servidor.estado) }
                        return ResultadoSincronizacion(enviadas = marcas.size)
                    }
                    respuesta.code() == 401 -> return ResultadoSincronizacion(codigoHttp = 401, sinSesion = true)
                    else -> return ResultadoSincronizacion(rechazadas = pendientes.size, codigoHttp = respuesta.code())
                }
            } catch (e: IOException) {
                return ResultadoSincronizacion(sinConexion = true)
            }
        }

        for (entity in pendientes) {
            try {
                val respuesta = api.registrarMarca(entity.aRequest())
                when {
                    respuesta.isSuccessful -> {
                        // El estado lo decide el servidor (geocerca, precisión, ubicación simulada)
                        val cuerpo = respuesta.body()
                            ?: return ResultadoSincronizacion(
                                enviadas = enviadas,
                                rechazadas = rechazadas + 1,
                                codigoHttp = respuesta.code(),
                                respuestaInesperada = true
                            )
                        val estadoServidor = cuerpo.estado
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

    suspend fun actualizarDesdeBackend(anio: Int, mes: Int) {
        val respuesta = api.obtenerMisMarcasDelMes(anio, mes)
        if (!respuesta.isSuccessful) {
            throw IOException("El servidor rechazó la consulta de marcas (HTTP ${respuesta.code()}).")
        }
        val marcas = respuesta.body()
            ?: throw IOException("El servidor devolvió una lista de marcas vacía.")
        dao.insertarTodas(marcas.map { it.toEntity() })
    }

    private fun MarcaAsistenciaResponse.toEntity(): MarcaEntity {
        val marcaFechaHora = try {
            LocalDateTime.parse(fechaHora)
        } catch (e: DateTimeException) {
            throw IOException("El servidor devolvió una fecha de asistencia inválida.", e)
        }
        val instant = marcaFechaHora.atZone(ZONA_CHILE).toInstant()
        val hora = marcaFechaHora.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm", Locale.US))
        val fecha = marcaFechaHora.toLocalDate().format(FECHA_DISPLAY_FORMATO)
        return MarcaEntity(
            id = id,
            tipo = tipo,
            hora = hora,
            fecha = fecha,
            ubicacionFaena = ubicacionFaena,
            estado = estado,
            sincronizada = true,
            creadoEn = instant.toEpochMilli(),
            latitud = latitud,
            longitud = longitud,
            precisionMetros = precisionMetros,
            esSimulada = esSimulada
        )
    }

    /** La hora enviada nace de la captura persistida en Room, no del instante de sincronización. */
    private fun MarcaEntity.aRequest() = RegistrarMarcaRequest(
        id = id,
        tipo = tipo,
        estado = EstadoMarca.PENDIENTE,
        fechaHora = FECHA_HORA_FORMATO.format(
            Date(creadoEn).toInstant().atZone(ZONA_CHILE).toLocalDateTime()
        ),
        ubicacionFaena = ubicacionFaena,
        latitud = latitud,
        longitud = longitud,
        precisionMetros = precisionMetros,
        esSimulada = esSimulada
    )

    private companion object {
        val ZONA_CHILE: ZoneId = ZoneId.of("America/Santiago")
        val FECHA_HORA_FORMATO: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        val FECHA_DISPLAY_FORMATO: DateTimeFormatter =
            DateTimeFormatter.ofPattern("d 'de' MMMM", Locale.forLanguageTag("es"))
    }
}
