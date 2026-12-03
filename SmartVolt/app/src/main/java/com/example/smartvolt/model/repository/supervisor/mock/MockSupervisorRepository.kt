package com.example.smartvolt.model.repository.supervisor.mock

import com.example.smartvolt.model.domain.Supervisor
import com.example.smartvolt.model.repository.supervisor.SupervisorRepository
import kotlinx.coroutines.delay

class MockSupervisorRepository : SupervisorRepository {
    override suspend fun obtenerPerfil(): Supervisor {
        delay(DatosMockSupervisor.LATENCIA_MS)
        return DatosMockSupervisor.supervisor
    }
}