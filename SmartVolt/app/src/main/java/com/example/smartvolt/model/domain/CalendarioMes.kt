package com.example.smartvolt.model.domain

import java.util.Calendar
import java.util.Locale

val NOMBRES_MES = listOf(
    "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
    "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
)

/** Cabecera del calendario del historial: semana que empieza en lunes. */
val DIAS_SEMANA_LUNES = listOf("L", "M", "M", "J", "V", "S", "D")

/** Cantidad de días de un mes (mes 0..11). */
fun diasEnMes(anio: Int, mes: Int): Int =
    Calendar.getInstance().apply { clear(); set(anio, mes, 1) }
        .getActualMaximum(Calendar.DAY_OF_MONTH)

/**
 * Celdas de un mes con semana lunes-domingo (mes 0..11).
 * 0 = celda vacía (antes del día 1 o relleno final). Siempre múltiplo de 7.
 */
fun celdasDelMes(anio: Int, mes: Int): List<Int> {
    val primero = Calendar.getInstance().apply { clear(); set(anio, mes, 1) }
    // DAY_OF_WEEK: domingo = 1 ... sábado = 7  ->  lunes = 0 ... domingo = 6
    val vaciasInicio = (primero.get(Calendar.DAY_OF_WEEK) + 5) % 7
    val dias = (1..diasEnMes(anio, mes)).toList()
    val total = vaciasInicio + dias.size
    val relleno = (7 - total % 7) % 7
    return List(vaciasInicio) { 0 } + dias + List(relleno) { 0 }
}

/** (2026, 11, 3) -> "2026-12-03". El mes llega en 0..11. */
fun isoDe(anio: Int, mes: Int, dia: Int): String =
    String.format(Locale.US, "%04d-%02d-%02d", anio, mes + 1, dia)

/** "2026-12-03" -> Triple(2026, 11, 3) con el mes en 0..11. Null si no se puede leer. */
fun partesDeIso(fechaIso: String): Triple<Int, Int, Int>? {
    val partes = fechaIso.split("-")
    if (partes.size != 3) return null
    val anio = partes[0].toIntOrNull() ?: return null
    val mes = partes[1].toIntOrNull() ?: return null
    val dia = partes[2].toIntOrNull() ?: return null
    if (mes !in 1..12 || dia !in 1..31) return null
    return Triple(anio, mes - 1, dia)
}