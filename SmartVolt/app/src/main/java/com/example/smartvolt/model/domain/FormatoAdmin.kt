package com.example.smartvolt.model.domain

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Formateo de fechas y montos para las vistas del administrador (sin java.time: minSdk 24). */
object FormatoAdmin {
    private val LOCALE = Locale("es", "CL")
    private val MESES_CORTOS = listOf(
        "ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic"
    )

    /** "Jueves 3 de diciembre de 2026" */
    fun fechaLarga(fecha: Date = Date()): String {
        val dia = SimpleDateFormat("EEEE", LOCALE).format(fecha).replaceFirstChar { it.uppercase() }
        val resto = SimpleDateFormat("d 'de' MMMM 'de' yyyy", LOCALE).format(fecha)
        return "$dia $resto"
    }

    /** "3 dic 2026" */
    fun fechaCorta(fecha: Date = Date()): String {
        val c = Calendar.getInstance().apply { time = fecha }
        return "${c.get(Calendar.DAY_OF_MONTH)} ${MESES_CORTOS[c.get(Calendar.MONTH)]} ${c.get(Calendar.YEAR)}"
    }

    /** "3 de diciembre de 2026" */
    fun fechaDeLaEn(fecha: Date = Date()): String =
        SimpleDateFormat("d 'de' MMMM 'de' yyyy", LOCALE).format(fecha)

    /** "diciembre" */
    fun mes(fecha: Date = Date()): String = SimpleDateFormat("MMMM", LOCALE).format(fecha)

    /** "Diciembre 2026" */
    fun mesAnio(fecha: Date = Date()): String =
        SimpleDateFormat("MMMM yyyy", LOCALE).format(fecha).replaceFirstChar { it.uppercase() }

    /** "17:30" */
    fun hora(fecha: Date = Date()): String = SimpleDateFormat("HH:mm", Locale.US).format(fecha)

    /** "$ 5.400.000" */
    fun pesos(monto: Long): String = "\$ " + NumberFormat.getIntegerInstance(LOCALE).format(monto)

    /** Fecha del período: 0 = mes actual, 1 = mes anterior, etc. */
    fun fechaPeriodo(offsetMeses: Int): Date =
        Calendar.getInstance().apply { add(Calendar.MONTH, -offsetMeses) }.time

    /** Período en formato de API ("2026-12"). */
    fun periodoApi(offsetMeses: Int): String =
        SimpleDateFormat("yyyy-MM", Locale.US).format(fechaPeriodo(offsetMeses))

    /** Convierte "2026-12" en "Diciembre 2026". */
    fun periodoATexto(periodo: String): String {
        val fecha = runCatching { SimpleDateFormat("yyyy-MM", Locale.US).parse(periodo) }.getOrNull()
        return if (fecha != null) mesAnio(fecha) else periodo
    }
}
