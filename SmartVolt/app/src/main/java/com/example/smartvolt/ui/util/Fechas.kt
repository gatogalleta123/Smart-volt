package com.example.smartvolt.ui.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Calendar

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

/** "2026-12-01","2026-12-03" -> "1 al 3 de diciembre". Si cruza de mes: "28 nov al 3 dic". */
fun fechaPeriodo(desdeIso: String, hastaIso: String): String {
    val desde = parsearIso(desdeIso) ?: return "$desdeIso al $hastaIso"
    val hasta = parsearIso(hastaIso) ?: return "$desdeIso al $hastaIso"
    return if (desdeIso.take(7) == hastaIso.take(7)) {
        val dia = SimpleDateFormat("d", ESPANOL)
        val mes = SimpleDateFormat("MMMM", ESPANOL)
        if (desdeIso == hastaIso) "${dia.format(hasta)} de ${mes.format(hasta)}"
        else "${dia.format(desde)} al ${dia.format(hasta)} de ${mes.format(hasta)}"
    } else {
        "${fechaCorta(desdeIso, conAnio = false)} al ${fechaCorta(hastaIso, conAnio = false)}"
    }
}

/** Día anterior a [hoyIso] en formato yyyy-MM-dd, o null si no se puede leer. */
private fun ayerIso(hoyIso: String): String? {
    val fecha = parsearIso(hoyIso) ?: return null
    val ayer = Calendar.getInstance().apply {
        time = fecha
        add(Calendar.DAY_OF_MONTH, -1)
    }
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(ayer.time)
}

/** "Hoy" o "Ayer" según [hoyIso]; cualquier otro día: "1 dic 2026". */
fun etiquetaDia(fechaIso: String, hoyIso: String): String = when (fechaIso) {
    hoyIso -> "Hoy"
    ayerIso(hoyIso) -> "Ayer"
    else -> fechaCorta(fechaIso)
}

/** Encabezado de grupo: "Hoy · 3 de diciembre" o "Ayer · 2 de diciembre". */
fun fechaGrupo(fechaIso: String, hoyIso: String): String {
    val fecha = parsearIso(fechaIso) ?: return fechaIso
    val diaYMes = SimpleDateFormat("d 'de' MMMM", ESPANOL).format(fecha)
    return "${etiquetaDia(fechaIso, hoyIso)} · $diaYMes"
}