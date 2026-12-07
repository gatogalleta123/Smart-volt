package com.example.smartvolt.model.domain

/** Datos mínimos de la sesión activa. Se guarda en DataStore y se reconstruye al abrir la app. */
data class SesionUsuario(
    val correo: String,
    val nombre: String,
    val rol: RolUsuario,
    /** ID del usuario en el backend (solo informativo: el servidor lo toma del JWT). */
    val trabajadorId: Long,
    val accessToken: String? = null,
    val tokenType: String = "Bearer",
    val faenaId: Long? = null,
    /** Token opaco para renovar el access token. Se rota en cada uso. */
    val refreshToken: String? = null
) {
    // Evita filtrar tokens si la sesión llega a imprimirse en un log
    override fun toString(): String =
        "SesionUsuario(correo=$correo, rol=$rol, trabajadorId=$trabajadorId)"
}