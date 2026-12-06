package com.example.smartvolt.model.repository.supervisor

import com.example.smartvolt.model.repository.auth.AuthRepository
import com.example.smartvolt.model.repository.auth.remote.RemoteAuthRepository
import com.example.smartvolt.model.repository.supervisor.mock.*
import com.example.smartvolt.model.repository.supervisor.remote.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ProveedorRepositorios {
    val supervisor: SupervisorRepository by lazy { RemoteSupervisorRepository() }
    val personal: PersonalRepository by lazy { RemotePersonalRepository() }
    val asistencia: AsistenciaSupervisorRepository by lazy { RemoteAsistenciaSupervisorRepository() }
    val incidencias: IncidenciaRepository by lazy { RemoteIncidenciaRepository() }
    val notificaciones: NotificacionRepository by lazy { RemoteNotificacionRepository() }
    val auth: AuthRepository by lazy { RemoteAuthRepository() }

    val fechaHoyIso: () -> String = {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
