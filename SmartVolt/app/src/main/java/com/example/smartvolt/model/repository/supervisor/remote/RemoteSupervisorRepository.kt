package com.example.smartvolt.model.repository.supervisor.remote

import com.example.smartvolt.geo.Perimetro
import com.example.smartvolt.model.domain.Faena
import com.example.smartvolt.model.domain.Supervisor
import com.example.smartvolt.model.remote.SesionAutenticada
import com.example.smartvolt.model.remote.RetrofitClient
import com.example.smartvolt.model.remote.api.PerfilApiService
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.model.repository.supervisor.SupervisorRepository

class RemoteSupervisorRepository(
    private val api: PerfilApiService = RetrofitClient.perfilApi
) : SupervisorRepository {

    override suspend fun obtenerPerfil(): Supervisor {
        val sesion = SesionAutenticada.actual
            ?: throw ErrorDeDatosException("No hay sesión activa. Inicia sesión nuevamente.")

        val respuesta = try { api.obtenerPropio() } catch (e: java.io.IOException) {
            throw ErrorDeDatosException("Sin conexión para cargar el perfil.", e)
        }
        if (!respuesta.isSuccessful) {
            throw ErrorDeDatosException("No se pudo cargar el perfil (HTTP ${respuesta.code()}).")
        }
        val perfil = respuesta.body() ?: throw ErrorDeDatosException("El servidor devolvió un perfil vacío.")

        val faena = Faena(
            id = perfil.faenaId.toString(),
            nombre = perfil.nombreFaena,
            direccion = perfil.direccionFaena,
            nombreSupervisor = perfil.nombreCompleto,
            perimetro = Perimetro(perfil.nombreFaena, perfil.latCentro, perfil.lonCentro, perfil.radioMetros)
        )

        return Supervisor(
            id = perfil.id.toString(),
            nombre = perfil.nombreCompleto,
            cargo = perfil.cargo,
            faena = faena
        )
    }
}
