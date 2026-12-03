package com.example.smartvolt.model.domain

/** Roles de la app .
 * En esta etapa solo hay vistas para TRABAJADOR y SUPERVISOR. */
enum class RolUsuario(val etiqueta: String) {
    TRABAJADOR("Trabajador"),
    SUPERVISOR("Supervisor"),
    ADMINISTRADOR("Administrador")
}