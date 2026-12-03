package com.example.smartvolt.model.domain

enum class CategoriaNotificacion(val etiqueta: String) {
    ASISTENCIA("Asistencia"),
    INCIDENCIAS("Incidencias"),
    SISTEMA("Sistema")
}

data class Notificacion(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val categoria: CategoriaNotificacion,
    val fechaIso: String,
    val hora: String,
    val leida: Boolean = false
)