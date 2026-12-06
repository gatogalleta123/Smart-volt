package com.example.smartvolt.model.navigation

import com.example.smartvolt.model.domain.RolUsuario

/** Pantalla inicial asociada a cada rol. */
fun RolUsuario.destinoInicial(): Destinos? = when (this) {
    RolUsuario.TRABAJADOR -> Destinos.Home
    RolUsuario.SUPERVISOR -> Destinos.HomeSupervisor
    RolUsuario.ADMINISTRADOR -> Destinos.HomeAdmin
}