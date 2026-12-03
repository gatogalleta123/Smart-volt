package com.example.smartvolt.ui.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ESPANOL = Locale("es")

private fun parsearIso(fechaIso: String): Date? =
    runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(fechaIso) }.getOrNull()

/** Fecha larga para el encabezado, p. ej. "Jueves 3 de diciembre". */
fun fechaCabecera(): String =
    SimpleDateFormat("EEEE d 'de' MMMM", ESPANOL).format(Date())
        .replaceFirstChar { it.uppercase() }

/** "2026-12-03" -> "Jueves 3 de diciembre de 2026". */
fun fechaLarga(fechaIso: String): String {
    val fecha = parsearIso(fechaIso) ?: return fechaIso
    return SimpleDateFormat("EEEE d 'de' MMMM 'de' yyyy", ESPANOL).format(fecha)
        .replaceFirstChar { it.uppercase() }
}

/** "2026-12-03" -> "3 dic 2026" (o "3 dic" sin año). Si no se puede leer, devuelve el texto tal cual. */
fun fechaCorta(fechaIso: String, conAnio: Boolean = true): String {
    val fecha = parsearIso(fechaIso) ?: return fechaIso
    val patron = if (conAnio) "d MMM yyyy" else "d MMM"
    // Algunas versiones de Android escriben "dic." con punto
    return SimpleDateFormat(patron, ESPANOL).format(fecha).replace(".", "")
}

/** "Hoy · 3 dic" si coincide con [hoyIso]; si no, "2 dic 2026". */
fun fechaRelativa(fechaIso: String, hoyIso: String): String =
    if (fechaIso == hoyIso) "Hoy · ${fechaCorta(fechaIso, conAnio = false)}"
    else fechaCorta(fechaIso)

/** Hora actual "HH:mm". */
fun horaActualTexto(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())