package com.example.smartvolt.model.repository.supervisor.mock

import com.example.smartvolt.model.domain.Notificacion
import com.example.smartvolt.model.repository.supervisor.NotificacionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Mantiene el estado en memoria para que "marcar como leídas" se refleje en toda la app. */
class MockNotificacionRepository : NotificacionRepository {

    private val estado = MutableStateFlow(DatosMockSupervisor.notificaciones)

    override fun observarNotificaciones(): Flow<List<Notificacion>> = estado.asStateFlow()

    override suspend fun marcarComoLeida(id: String) {
        estado.update { lista -> lista.map { if (it.id == id) it.copy(leida = true) else it } }
    }

    override suspend fun marcarTodasComoLeidas() {
        estado.update { lista -> lista.map { it.copy(leida = true) } }
    }
}