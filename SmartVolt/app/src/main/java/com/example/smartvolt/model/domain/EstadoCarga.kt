package com.example.smartvolt.model.domain

/**
 * Estado genérico de una pantalla que depende de datos (Mock hoy, backend Spring Boot mañana).
 * Cubre los 5 casos que muestra el mockup: cargando, vacío, sin conexión, error y datos.
 */
sealed interface EstadoCarga<out T> {
    data object Cargando : EstadoCarga<Nothing>
    data object Vacio : EstadoCarga<Nothing>
    data object SinConexion : EstadoCarga<Nothing>
    data class Fallo(val mensaje: String) : EstadoCarga<Nothing>
    data class Exito<out T>(val datos: T) : EstadoCarga<T>
}

/** Devuelve los datos si el estado es Exito; si no, null. */
fun <T> EstadoCarga<T>.datosOrNull(): T? = if (this is EstadoCarga.Exito) datos else null
