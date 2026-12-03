package com.example.smartvolt.model.repository.supervisor

/**
 * Error al obtener o guardar datos. Los repositorios (mock o Retrofit) lo lanzan
 * para que los ViewModels manejen un solo tipo de falla.
 */
class ErrorDeDatosException(
    mensaje: String,
    causa: Throwable? = null
) : Exception(mensaje, causa)