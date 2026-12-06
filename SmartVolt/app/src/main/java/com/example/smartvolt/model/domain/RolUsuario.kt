package com.example.smartvolt.model.domain

/** Roles disponibles en la aplicación. */
enum class RolUsuario(val etiqueta: String) {
    TRABAJADOR("Trabajador"),
    SUPERVISOR("Supervisor"),
    ADMINISTRADOR("Administrador");

    companion object {
        fun desdeEtiqueta(texto: String): RolUsuario? = entries.firstOrNull { it.etiqueta == texto }
    }
}