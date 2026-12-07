package com.example.smartvolt.model.remote

import com.example.smartvolt.model.domain.RolUsuario
import com.example.smartvolt.model.domain.SesionUsuario

/** Convierte la respuesta de login/refresh en sesión de dominio. Lanza IllegalStateException si es inválida. */
fun LoginResponseApi.aSesion(): SesionUsuario {
    val rolDominio = runCatching { RolUsuario.valueOf(rol) }.getOrElse {
        throw IllegalStateException("El servidor devolvió un rol no reconocido.", it)
    }
    val refresh = refreshToken?.takeIf { it.isNotBlank() }
        ?: throw IllegalStateException("El servidor no entregó el token de renovación.")
    return SesionUsuario(
        correo = correo,
        nombre = nombre,
        rol = rolDominio,
        trabajadorId = trabajadorId,
        accessToken = accessToken,
        tokenType = tokenType,
        faenaId = faenaId,
        refreshToken = refresh
    )
}