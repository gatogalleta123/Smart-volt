package com.example.smartvolt.model.remote.dto

data class TrabajadorFaenaResponse(
    val id: Long,
    val rut: String,
    val nombreCompleto: String,
    val cargo: String,
    val areaTrabajo: String?,
    val activo: Boolean?,
    val estadoHoy: String?,
    val horaEntrada: String?,
    val horaSalida: String?,
    val requiereRevision: Boolean?
)
