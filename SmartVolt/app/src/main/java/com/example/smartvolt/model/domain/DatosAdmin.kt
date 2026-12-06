package com.example.smartvolt.model.domain

/**
 * Perfil del administrador. Solo los datos necesarios para supervisar
 * (sin RUT, sueldo ni jornada, a diferencia del trabajador).
 */
data class DatosAdmin(
    val idAdmin: String = "ADM-001",
    val nombreCompleto: String = "Admin Ejemplo",
    val cargo: String = "Administrador de Obra",
    val rol: String = "Administrador",
    val faenaAsignada: String = "Faena Los Aromos",
    val fotoPendiente: Boolean = true
) {
    val primerNombre: String get() = nombreCompleto.substringBefore(" ")
}
