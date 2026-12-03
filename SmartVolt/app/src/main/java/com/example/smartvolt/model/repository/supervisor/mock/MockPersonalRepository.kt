package com.example.smartvolt.model.repository.supervisor.mock

import com.example.smartvolt.model.domain.MarcaPersonal
import com.example.smartvolt.model.domain.TrabajadorFaena
import com.example.smartvolt.model.repository.supervisor.PersonalRepository
import kotlinx.coroutines.delay

class MockPersonalRepository : PersonalRepository {

    override suspend fun obtenerPersonal(): List<TrabajadorFaena> {
        delay(DatosMockSupervisor.LATENCIA_MS)
        return DatosMockSupervisor.personal
    }

    override suspend fun obtenerTrabajador(id: String): TrabajadorFaena? {
        delay(DatosMockSupervisor.LATENCIA_MS)
        return DatosMockSupervisor.personal.firstOrNull { it.id == id }
    }

    override suspend fun obtenerMarcasDeTrabajador(id: String): List<MarcaPersonal> {
        delay(DatosMockSupervisor.LATENCIA_MS)
        return DatosMockSupervisor.marcasHistoricas
            .filter { it.trabajadorId == id }
            .sortedWith(compareByDescending<MarcaPersonal> { it.fechaIso }.thenByDescending { it.marca.hora })
    }
}