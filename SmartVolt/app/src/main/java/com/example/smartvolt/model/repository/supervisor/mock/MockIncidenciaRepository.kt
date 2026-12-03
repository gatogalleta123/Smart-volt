package com.example.smartvolt.model.repository.supervisor.mock

import com.example.smartvolt.model.domain.Incidencia
import com.example.smartvolt.model.repository.supervisor.IncidenciaRepository
import kotlinx.coroutines.delay

class MockIncidenciaRepository : IncidenciaRepository {

    override suspend fun obtenerPendientes(): List<Incidencia> {
        delay(DatosMockSupervisor.LATENCIA_MS)
        return DatosMockSupervisor.incidencias
    }

    override suspend fun obtenerPorId(id: String): Incidencia? {
        delay(DatosMockSupervisor.LATENCIA_MS)
        return DatosMockSupervisor.incidencias.firstOrNull { it.id == id }
    }
}