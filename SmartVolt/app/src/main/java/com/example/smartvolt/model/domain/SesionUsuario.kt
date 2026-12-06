package com.example.smartvolt.model.domain

/** Datos mínimos de la sesión activa. Se guarda en DataStore y se reconstruye al abrir la app. */
data class SesionUsuario(
    val correo: String,
    val nombre: String,
    val rol: RolUsuario,
    /** ID del usuario en el backend; se envía en cada marca sincronizada. */
    val trabajadorId: Long,
    val accessToken: String? = null,
    val tokenType: String = "Bearer",
    val faenaId: Long? = null
)