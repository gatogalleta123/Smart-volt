package com.example.smartvolt.model.domain

/** Roles de la app (la rúbrica exige 4). En esta etapa solo hay vistas para TRABAJADOR y SUPERVISOR. */
enum class RolUsuario(val etiqueta: String) {
    TRABAJADOR("Trabajador"),
    SUPERVISOR("Supervisor"),
    RECURSOS_HUMANOS("Recursos Humanos"),
    GERENCIA("Gerencia")
}