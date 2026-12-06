package com.example.smartvolt.model.repository.health

import com.example.smartvolt.model.remote.RetrofitClient
import java.io.IOException

sealed interface ResultadoDisponibilidad {
    data object Disponible : ResultadoDisponibilidad
    data object TemporalmenteNoDisponible : ResultadoDisponibilidad
    data class Error(val mensaje: String) : ResultadoDisponibilidad
}

interface HealthRepository {
    suspend fun comprobarDisponibilidad(): ResultadoDisponibilidad
}

class RemoteHealthRepository : HealthRepository {
    private var solicitudDeDespertarEnviada = false

    override suspend fun comprobarDisponibilidad(): ResultadoDisponibilidad {
        despertarServidorSiEsNecesario()

        val respuesta = try {
            RetrofitClient.healthApi.comprobarDisponibilidad()
        } catch (error: IOException) {
            return ResultadoDisponibilidad.TemporalmenteNoDisponible
        }
        respuesta.body()?.close()
        respuesta.errorBody()?.close()

        return when (respuesta.code()) {
            200 -> ResultadoDisponibilidad.Disponible
            502, 503, 504 -> ResultadoDisponibilidad.TemporalmenteNoDisponible
            else -> ResultadoDisponibilidad.Error(
                "El servidor respondió con un error (HTTP ${respuesta.code()}). Puedes volver a intentarlo."
            )
        }
    }

    private suspend fun despertarServidorSiEsNecesario() {
        if (solicitudDeDespertarEnviada) return
        solicitudDeDespertarEnviada = true

        try {
            val respuesta = RetrofitClient.healthApi.despertarServidor()
            respuesta.body()?.close()
            respuesta.errorBody()?.close()
        } catch (error: IOException) {
            // La comprobación de salud determinará si el servicio ya terminó de iniciar.
        }
    }
}
