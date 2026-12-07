package com.example.smartvolt.model.repository

/** Resultado de un intento de sincronización. */
data class ResultadoSincronizacion(
    val enviadas: Int = 0,
    val rechazadas: Int = 0,
    /** Código HTTP de la última respuesta rechazada por el servidor, si hubo. */
    val codigoHttp: Int? = null,
    val sinConexion: Boolean = false,
    val sinSesion: Boolean = false,
    val respuestaInesperada: Boolean = false
)