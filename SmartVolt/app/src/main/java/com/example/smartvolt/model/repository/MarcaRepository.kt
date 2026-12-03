package com.example.smartvolt.model.repository

import com.example.smartvolt.model.domain.EstadoMarca
import com.example.smartvolt.model.domain.RegistroMarca
import com.example.smartvolt.model.domain.TipoMarca
import com.example.smartvolt.model.local.dao.MarcaDao
import com.example.smartvolt.model.local.entity.MarcaEntity
import com.example.smartvolt.model.local.entity.toEntity
import com.example.smartvolt.model.local.entity.toModel
import com.example.smartvolt.model.remote.RetrofitClient
import com.example.smartvolt.model.remote.dto.RegistrarMarcaRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

class MarcaRepository(private val dao: MarcaDao) {

    private val api = RetrofitClient.asistenciaApi

    fun observarMarcas(): Flow<List<RegistroMarca>> =
        dao.observarTodas().map { lista -> lista.map(MarcaEntity::toModel) }

    /**
     * Guarda la marca en la base de datos local (Room) como PENDIENTE.
     */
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

    /**
     * Envía las marcas PENDIENTES a Spring Boot mediante Retrofit y actualiza su estado a VALIDADA.
     */
    suspend fun sincronizarMarcasConServidor(): Int {
        val pendientes = dao.pendientesDeSincronizar()
        if (pendientes.isEmpty()) return 0

        var enviadasConExito = 0

        for (entity in pendientes) {
            try {
                val request = RegistrarMarcaRequest(
                    id = entity.id,
                    trabajadorId = 2L, // ID del operario autenticado
                    tipo = entity.tipo,
                    estado = EstadoMarca.PENDIENTE,
                    fechaHora = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).format(Date(entity.creadoEn)),
                    ubicacionFaena = entity.ubicacionFaena
                )

                val respuesta = api.registrarMarca(request)
                if (respuesta.isSuccessful) {
                    dao.marcarComoSincronizada(entity.id, EstadoMarca.VALIDADA)
                    enviadasConExito++
                }
            } catch (e: Exception) {
                // Si falla la red, la marca permanece PENDIENTE en Room para reintentar después
                e.printStackTrace()
            }
        }
        return enviadasConExito
    }

    /**
     * Retorna el flujo de marcas del mes en curso (del 1 al último día del mes)
     */
    fun observarMarcasDelMes(): Flow<List<RegistroMarca>> {
        val inicio = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val fin = (inicio.clone() as Calendar).apply {
            add(Calendar.MONTH, 1)
        }

        return dao.observarEntre(inicio.timeInMillis, fin.timeInMillis)
            .map { lista -> lista.map(MarcaEntity::toModel) }
    }

    /**
     * Envía las marcas PENDIENTES de Room al backend de Spring Boot mediante Retrofit.
     */
    suspend fun sincronizarPendientes(): Int {
        val pendientes = dao.pendientesDeSincronizar()
        if (pendientes.isEmpty()) return 0

        var enviadas = 0
        for (entity in pendientes) {
            try {
                val request = RegistrarMarcaRequest(
                    id = entity.id,
                    trabajadorId = 2L,
                    tipo = entity.tipo,
                    estado = EstadoMarca.PENDIENTE,
                    fechaHora = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).format(Date(entity.creadoEn)),
                    ubicacionFaena = entity.ubicacionFaena
                )

                val respuesta = api.registrarMarca(request)
                if (respuesta.isSuccessful) {
                    dao.marcarComoSincronizada(entity.id, EstadoMarca.VALIDADA)
                    enviadas++
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return enviadas
    }


}
