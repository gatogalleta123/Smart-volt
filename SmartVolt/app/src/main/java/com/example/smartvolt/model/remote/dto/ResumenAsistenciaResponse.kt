package com.example.smartvolt.model.remote.dto

data class ResumenAsistenciaResponse(
    val faenaId: Long,
    val nombreFaena: String,
    val totalAsignados: Int,
    val presentes: Int,
    val faltantes: Int,
    val porRevisar: Int,
    val porcentajeAsistencia: Double
)