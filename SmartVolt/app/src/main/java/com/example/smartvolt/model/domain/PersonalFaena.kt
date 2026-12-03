package com.example.smartvolt.model.domain

import com.example.smartvolt.geo.Perimetro

/** Presencia del trabajador en la faena hoy. La revisión pendiente es un dato aparte. */
enum class EstadoPresencia(val etiqueta: String) {
    PRESENTE("Presente"),
    FALTANTE("Faltante")
}

/** Faena con su perímetro de geocerca (datos sintéticos en el MVP). */
data class Faena(
    val id: String,
    val nombre: String,
    val direccion: String,
    val nombreSupervisor: String,
    val perimetro: Perimetro
)

data class Supervisor(
    val id: String,
    val nombre: String,
    val cargo: String,
    val faena: Faena
)

/** Trabajador asignado a una faena, con su estado de asistencia del día. */
data class TrabajadorFaena(
    val id: String,
    val nombre: String,
    val cargo: String,
    val faenaId: String,
    val horaEntrada: String? = null,
    val horaSalida: String? = null,
    val presencia: EstadoPresencia,
    val requiereRevision: Boolean = false
)

/** Marca de un trabajador. Reutiliza [RegistroMarca]; [fechaIso] (yyyy-MM-dd) permite filtrar y ordenar. */
data class MarcaPersonal(
    val trabajadorId: String,
    val trabajadorNombre: String,
    val fechaIso: String,
    val marca: RegistroMarca,
    val latitud: Double? = null,
    val longitud: Double? = null
)

data class ResumenAsistencia(
    val asignados: Int,
    val presentes: Int,
    val faltantes: Int,
    val porRevisar: Int
) {
    /** Texto del badge de "Personal en obra", p. ej. "12/15". */
    val progreso: String get() = "$presentes/$asignados"
}

data class ResumenPeriodo(
    val desdeIso: String,
    val hastaIso: String,
    val asistidos: Int,
    val ausentes: Int
) {
    val porcentajeAsistencia: Int
        get() = if (asistidos + ausentes == 0) 0 else asistidos * 100 / (asistidos + ausentes)
}