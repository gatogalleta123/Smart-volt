package com.example.smartvolt.model.remote.dto

data class AvisoResponse(
    val id: Long,
    val faenaId: Long,
    val titulo: String,
    val mensaje: String,
    val categoria: String,
    val autorNombre: String,
    val leido: Boolean?,
    val creadoEn: String?
)