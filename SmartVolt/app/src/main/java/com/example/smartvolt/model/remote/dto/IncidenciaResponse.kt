package com.example.smartvolt.model.remote.dto

data class IncidenciaResponse(
    val id: Long,
    val trabajadorId: Long,
    val nombreTrabajador: String,
    val rutTrabajador: String?,
    val marcaId: String?,
    val tipo: String,
    val tituloTipo: String?,
    val estado: String,
    val distanciaMetros: Int?,
    val precisionMetros: Int?,
    val observaciones: String?,
    val resueltoPor: String?,
    val fechaResolucion: String?,
    val creadoEn: String?
)


