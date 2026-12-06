package com.example.smartvolt.model.repository.auth.mock

import com.example.smartvolt.model.domain.RolUsuario
import com.example.smartvolt.model.domain.SesionUsuario
import com.example.smartvolt.model.repository.auth.AuthRepository
import com.example.smartvolt.model.repository.auth.CredencialesInvalidasException
import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import kotlinx.coroutines.delay

/** Cuentas ficticias, una por rol. Los IDs coinciden con los datos de prueba del backend (02-data-smartvolt.sql). */
class MockAuthRepository : AuthRepository {

    private data class CuentaMock(
        val password: String,
        val nombre: String,
        val rol: RolUsuario,
        val trabajadorId: Long
    )

    private val cuentas = mapOf(
        "trabajador@smartvolt.cl" to CuentaMock("Hola#1234", "Juan Pérez", RolUsuario.TRABAJADOR, 2L),
        "supervisor@smartvolt.cl" to CuentaMock("Super#1234", "Andrés Morales", RolUsuario.SUPERVISOR, 1L),
        "admin@smartvolt.cl" to CuentaMock("Admin#1234", "Admin Ejemplo", RolUsuario.ADMINISTRADOR, 7L)
    )

    override suspend fun iniciarSesion(correo: String, password: String): SesionUsuario {
        delay(DatosMockSupervisor.LATENCIA_MS)
        val correoNormalizado = correo.trim().lowercase()
        val cuenta = cuentas[correoNormalizado]
        if (cuenta == null || cuenta.password != password) throw CredencialesInvalidasException()
        return SesionUsuario(correoNormalizado, cuenta.nombre, cuenta.rol, cuenta.trabajadorId)
    }
}