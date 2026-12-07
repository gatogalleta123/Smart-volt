package com.example.smartvolt.model.remote.dto

/** El autor lo determina el servidor a partir del JWT. */
data class CrearAvisoRequest(
    val faenaId: Long,
    val titulo: String,
    val mensaje: String,
    val categoria: String = "GENERAL"
)