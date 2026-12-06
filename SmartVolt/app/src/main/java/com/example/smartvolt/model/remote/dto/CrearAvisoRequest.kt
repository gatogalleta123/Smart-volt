package com.example.smartvolt.model.remote.dto

data class CrearAvisoRequest(
    val faenaId: Long,
    val titulo: String,
    val mensaje: String,
    val categoria: String = "GENERAL",
    val autorNombre: String
)
