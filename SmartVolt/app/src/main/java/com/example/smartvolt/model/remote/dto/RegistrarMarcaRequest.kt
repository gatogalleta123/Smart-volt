package com.example.smartvolt.model.remote.dto

import com.example.smartvolt.model.domain.EstadoMarca
import com.example.smartvolt.model.domain.TipoMarca

/**
 * Solicitud de registro de marca enviada a Spring Boot.
 * La identidad del trabajador la toma el servidor del JWT; el estado (VALIDADA/PENDIENTE)
 * lo calcula el servidor según geocerca, precisión y ubicación simulada.
 */
data class RegistrarMarcaRequest(
    val id: String,                  // UUID generado localmente en Room
    val tipo: TipoMarca,
    val estado: EstadoMarca = EstadoMarca.PENDIENTE, // obsoleto: el servidor lo ignora
    val fechaHora: String,           // Formato ISO ("2026-10-23T08:15:00")
    val ubicacionFaena: String,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val precisionMetros: Float? = null,
    val esSimulada: Boolean = false
)