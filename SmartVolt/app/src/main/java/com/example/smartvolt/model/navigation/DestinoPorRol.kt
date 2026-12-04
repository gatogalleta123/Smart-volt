package com.example.smartvolt.model.navigation

import com.example.smartvolt.model.domain.RolUsuario

/** Pantalla inicial de cada rol. Null si el rol no tiene vistas en la app móvil. */
fun RolUsuario.destinoInicial(): Destinos? = when (this) {
    RolUsuario.TRABAJADOR -> Destinos.Home
    RolUsuario.SUPERVISOR -> Destinos.HomeSupervisor
    RolUsuario.ADMINISTRADOR -> null
}