package com.example.smartvolt.geo

import com.example.smartvolt.model.domain.TipoIncidencia

/** Traduce el resultado del validador de ubicación a incidencia. Null si la ubicación es válida. */
fun ResultadoUbicacion.toTipoIncidencia(): TipoIncidencia? = when (this) {
    ResultadoUbicacion.VALIDA -> null
    ResultadoUbicacion.FUERA_DE_PERIMETRO -> TipoIncidencia.UBICACION_FUERA_PERIMETRO
    ResultadoUbicacion.PRECISION_INSUFICIENTE -> TipoIncidencia.PRECISION_INSUFICIENTE
    ResultadoUbicacion.SIMULADA -> TipoIncidencia.UBICACION_SIMULADA
    ResultadoUbicacion.SIN_LECTURA -> TipoIncidencia.SIN_LECTURA_UBICACION
}