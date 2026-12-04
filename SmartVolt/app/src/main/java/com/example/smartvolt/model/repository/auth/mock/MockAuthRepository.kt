package com.example.smartvolt.model.repository.auth.mock

import com.example.smartvolt.model.domain.RolUsuario
import com.example.smartvolt.model.domain.SesionUsuario
import com.example.smartvolt.model.repository.auth.AuthRepository
import com.example.smartvolt.model.repository.auth.CredencialesInvalidasException
import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import kotlinx.coroutines.delay

/** Cuentas ficticias, una por rol. No contienen datos reales. */
class MockAuthRepository : AuthRepository {

    private data class CuentaMock(val password: String, val nombre: String, val rol: RolUsuario)

    private val cuentas = mapOf(
        "trabajador@smartvolt.cl" to CuentaMock("Hola#1234", "Juan Pérez", RolUsuario.TRABAJADOR),
        "supervisor@smartvolt.cl" to CuentaMock("Super#1234", "Andrés Morales", RolUsuario.SUPERVISOR)
    )

    override suspend fun iniciarSesion(correo: String, password: String): SesionUsuario {
        delay(DatosMockSupervisor.LATENCIA_MS)
        val correoNormalizado = correo.trim().lowercase()
        val cuenta = cuentas[correoNormalizado]
        if (cuenta == null || cuenta.password != password) throw CredencialesInvalidasException()
        return SesionUsuario(correoNormalizado, cuenta.nombre, cuenta.rol)
    }
}