package com.example.smartvolt.model.domain

import com.example.smartvolt.geo.Geocerca
import com.example.smartvolt.geo.Perimetro
import kotlin.math.roundToInt

/** Entrada y salida de un trabajador en una fecha (yyyy-MM-dd). */
data class ResumenJornada(
    val entrada: MarcaPersonal? = null,
    val salida: MarcaPersonal? = null
) {
    val tieneEntrada: Boolean get() = entrada != null

    companion object {
        /** Primera entrada y última salida del día. Ignora colaciones y horas extra. */
        fun de(marcas: List<MarcaPersonal>, fechaIso: String): ResumenJornada {
            val delDia = marcas.filter { it.fechaIso == fechaIso }
            return ResumenJornada(
                entrada = delDia.filter { it.marca.tipo == TipoMarca.ENTRADA }
                    .minByOrNull { it.marca.hora },
                salida = delDia.filter { it.marca.tipo == TipoMarca.SALIDA }
                    .maxByOrNull { it.marca.hora }
            )
        }
    }
}

/** Posición de la marca de un trabajador respecto del perímetro de la faena. */
data class PuntoMapa(
    val trabajadorId: String,
    val nombre: String,
    val hora: String,
    val latitud: Double,
    val longitud: Double,
    val dentroDelPerimetro: Boolean,
    val metrosFueraDelLimite: Int
)

/** Null si la marca no trae coordenadas. */
fun MarcaPersonal.aPuntoMapa(perimetro: Perimetro): PuntoMapa? {
    val lat = latitud ?: return null
    val lon = longitud ?: return null
    val distancia = Geocerca.distanciaMetros(lat, lon, perimetro.latCentro, perimetro.lonCentro)
    return PuntoMapa(
        trabajadorId = trabajadorId,
        nombre = trabajadorNombre,
        hora = marca.hora,
        latitud = lat,
        longitud = lon,
        dentroDelPerimetro = distancia <= perimetro.radioMetros,
        metrosFueraDelLimite = (distancia - perimetro.radioMetros).coerceAtLeast(0.0).roundToInt()
    )
}

/**
 * Un punto por trabajador (su última marca con coordenadas).
 * Los que están fuera del perímetro van primero para que el supervisor los vea antes.
 */
fun puntosDelDia(marcas: List<MarcaPersonal>, perimetro: Perimetro): List<PuntoMapa> =
    marcas.sortedByDescending { it.marca.hora }
        .distinctBy { it.trabajadorId }
        .mapNotNull { it.aPuntoMapa(perimetro) }
        .sortedWith(compareBy<PuntoMapa> { it.dentroDelPerimetro }.thenBy { it.nombre })