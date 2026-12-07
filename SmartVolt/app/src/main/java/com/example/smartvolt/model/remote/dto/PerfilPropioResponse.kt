package com.example.smartvolt.model.remote.dto

data class PerfilPropioResponse(
    val id: Long,
    val rut: String,
    val nombreCompleto: String,
    val correo: String,
    val rol: String,
    val cargo: String,
    val areaTrabajo: String?,
    val tipoContrato: String?,
    val horasSemanales: Int?,
    val sueldoBruto: Double?,
    val sueldoLiquido: Double?,
    val faenaId: Long,
    val nombreFaena: String,
    val direccionFaena: String,
    val latCentro: Double,
    val lonCentro: Double,
    val radioMetros: Double
)
