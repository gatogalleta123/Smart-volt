package com.example.smartvolt.model.repository.supervisor

import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import com.example.smartvolt.model.repository.supervisor.mock.MockAsistenciaSupervisorRepository
import com.example.smartvolt.model.repository.supervisor.mock.MockIncidenciaRepository
import com.example.smartvolt.model.repository.supervisor.mock.MockNotificacionRepository
import com.example.smartvolt.model.repository.supervisor.mock.MockPersonalRepository
import com.example.smartvolt.model.repository.supervisor.mock.MockSupervisorRepository
import com.example.smartvolt.model.repository.auth.AuthRepository
import com.example.smartvolt.model.repository.auth.mock.MockAuthRepository

/**
 * Punto único de creación de los repositorios del supervisor.
 *
 * Para pasar a backend real, reemplazar cada `Mock...()` por su implementación Retrofit
 * (p. ej. `RetrofitPersonalRepository(api)`). Las pantallas y ViewModels no cambian.
 */
object ProveedorRepositorios {
    val supervisor: SupervisorRepository by lazy { MockSupervisorRepository() }
    val personal: PersonalRepository by lazy { MockPersonalRepository() }
    val asistencia: AsistenciaSupervisorRepository by lazy { MockAsistenciaSupervisorRepository() }
    val incidencias: IncidenciaRepository by lazy { MockIncidenciaRepository() }
    val notificaciones: NotificacionRepository by lazy { MockNotificacionRepository() }
    val auth: AuthRepository by lazy { MockAuthRepository() }   // <- nueva
    /**
     * Fecha "de hoy" (yyyy-MM-dd) que usan los ViewModels del supervisor.
     * Con datos mock se fija en la fecha de los datos sintéticos para que la demo
     * funcione cualquier día. Con backend real: `val fechaHoyIso: () -> String = ::hoyIso`.
     */
    val fechaHoyIso: () -> String = { DatosMockSupervisor.FECHA_HOY }
}