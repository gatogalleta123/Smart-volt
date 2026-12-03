package com.example.smartvolt.model.remote.dto

import com.example.smartvolt.model.domain.EstadoMarca
import com.example.smartvolt.model.domain.TipoMarca

/**
 * Respuesta recibida desde el servidor tras procesar la marca.
 */
data class MarcaAsistenciaResponse(
    val id: String,
    val trabajadorId: Long,
    val nombreTrabajador: String?,
    val tipo: TipoMarca,
    val tipoDisplay: String?,
    val estado: EstadoMarca,
    val fechaHora: String,
    val ubicacionFaena: String,
    val latitud: Double?,
    val longitud: Double?,
    val precisionMetros: Float?,
    val esSimulada: Boolean,
    val creadoEn: String
)
