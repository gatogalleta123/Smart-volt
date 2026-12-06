package com.example.smartvolt.model.remote.dto

data class ResolverIncidenciaRequest(
    val nuevoEstado: String, // "APROBADA" o "RECHAZADA"
    val observaciones: String? = null
)