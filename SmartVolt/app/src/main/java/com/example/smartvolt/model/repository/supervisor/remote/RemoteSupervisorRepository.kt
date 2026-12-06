package com.example.smartvolt.model.repository.supervisor.remote

import com.example.smartvolt.geo.Perimetro
import com.example.smartvolt.model.domain.Faena
import com.example.smartvolt.model.domain.Supervisor
import com.example.smartvolt.model.remote.SesionAutenticada
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.model.repository.supervisor.SupervisorRepository

class RemoteSupervisorRepository : SupervisorRepository {

    override suspend fun obtenerPerfil(): Supervisor {
        val sesion = SesionAutenticada.actual
            ?: throw ErrorDeDatosException("No hay sesión activa. Inicia sesión nuevamente.")

        val faenaId = sesion.faenaId ?: 1L

        val faena = Faena(
            id = faenaId.toString(),
            nombre = "Faena Asignada",
            direccion = "Obra Principal",
            nombreSupervisor = sesion.nombre,
            perimetro = Perimetro("Faena", -33.4489, -70.6693, 150.0)
        )

        return Supervisor(
            id = sesion.trabajadorId.toString(),
            nombre = sesion.nombre,
            cargo = "Supervisor de Obra",
            faena = faena
        )
    }
}
