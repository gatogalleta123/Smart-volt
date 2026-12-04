package com.example.smartvolt.model.domain

/** Filtros de la pantalla Avisos, según la categoría de la notificación. */
enum class FiltroNotificacion(val etiqueta: String, private val categoria: CategoriaNotificacion?) {
    TODAS("Todas", null),
    ASISTENCIA("Asistencia", CategoriaNotificacion.ASISTENCIA),
    INCIDENCIAS("Incidencias", CategoriaNotificacion.INCIDENCIAS),
    SISTEMA("Sistema", CategoriaNotificacion.SISTEMA);

    fun incluye(notificacion: Notificacion): Boolean =
        categoria == null || notificacion.categoria == categoria
}

fun List<Notificacion>.filtrarNotificaciones(filtro: FiltroNotificacion): List<Notificacion> =
    filter(filtro::incluye)

fun List<Notificacion>.contarSinLeer(): Int = count { !it.leida }

/** Agrupa por fecha (yyyy-MM-dd): días más recientes primero y, dentro de cada día, la hora más reciente primero. */
fun List<Notificacion>.agruparPorFecha(): List<Pair<String, List<Notificacion>>> =
    groupBy { it.fechaIso }
        .toList()
        .sortedByDescending { it.first }
        .map { (fecha, lista) -> fecha to lista.sortedByDescending { it.hora } }