package com.example.smartvolt.geo

import kotlin.math.cos

/** Posición de una marca dentro del esquema de la faena (x e y entre 0 y 1; 0.5 = centro, norte arriba). */
data class PosicionEsquema(
    val x: Float,
    val y: Float,
    /** true si la marca quedó más lejos de lo que cabe en el esquema y se dibujó en el borde. */
    val fueraDeEscala: Boolean
)

object EsquemaFaena {
    /** El esquema abarca [ESCALA] veces el radio del perímetro, medido desde el centro hasta el borde. */
    const val ESCALA = 1.5
    const val MARGEN = 0.05f
    private const val METROS_POR_GRADO = 111_320.0

    /** Radio del perímetro dibujado, como fracción del lado del esquema. */
    val FRACCION_PERIMETRO: Float = (0.5 / ESCALA).toFloat()

    fun posicionEn(latitud: Double, longitud: Double, perimetro: Perimetro): PosicionEsquema {
        val metrosNorte = (latitud - perimetro.latCentro) * METROS_POR_GRADO
        val metrosEste = (longitud - perimetro.lonCentro) * METROS_POR_GRADO *
                cos(Math.toRadians(perimetro.latCentro))
        val mitad = perimetro.radioMetros * ESCALA

        val x = (0.5 + metrosEste / (2 * mitad)).toFloat()
        val y = (0.5 - metrosNorte / (2 * mitad)).toFloat()
        val xAcotada = x.coerceIn(MARGEN, 1f - MARGEN)
        val yAcotada = y.coerceIn(MARGEN, 1f - MARGEN)

        return PosicionEsquema(
            x = xAcotada,
            y = yAcotada,
            fueraDeEscala = xAcotada != x || yAcotada != y
        )
    }
}