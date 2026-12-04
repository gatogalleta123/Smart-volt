package com.example.smartvolt.model.repository.auth

import com.example.smartvolt.model.domain.SesionUsuario

/** Lanzada cuando el correo o la contraseña no coinciden con ninguna cuenta. */
class CredencialesInvalidasException(
    mensaje: String = "Correo o contraseña incorrectos."
) : Exception(mensaje)

/**
 * Contrato de autenticación. Puede lanzar [CredencialesInvalidasException] y
 * [com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException].
 * La implementación Retrofit solo reemplaza al mock en ProveedorRepositorios.
 */
interface AuthRepository {
    suspend fun iniciarSesion(correo: String, password: String): SesionUsuario
}