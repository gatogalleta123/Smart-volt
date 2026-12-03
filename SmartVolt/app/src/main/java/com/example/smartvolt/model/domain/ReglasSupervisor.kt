package com.example.smartvolt.model.domain

import java.text.Normalizer

/** Filtros de la pantalla Asistencia. Una marca por revisar prevalece sobre la presencia. */
enum class FiltroAsistencia(val etiqueta: String) {
    TODOS("Todos"),
    PRESENTES("Presentes"),
    FALTANTES("Faltantes"),
    PENDIENTES("Pendientes");

    fun incluye(trabajador: TrabajadorFaena): Boolean = when (this) {
        TODOS -> true
        PENDIENTES -> trabajador.requiereRevision
        PRESENTES -> !trabajador.requiereRevision &&
                trabajador.presencia == EstadoPresencia.PRESENTE
        FALTANTES -> !trabajador.requiereRevision &&
                trabajador.presencia == EstadoPresencia.FALTANTE
    }
}

/** Filtros de Revisiones pendientes, según la categoría de la incidencia. */
enum class FiltroIncidencia(val etiqueta: String, private val categoria: CategoriaIncidencia?) {
    TODAS("Todas", null),
    VALIDACION("Validación", CategoriaIncidencia.VALIDACION),
    UBICACION("Ubicación", CategoriaIncidencia.UBICACION);

    fun incluye(incidencia: Incidencia): Boolean =
        categoria == null || incidencia.tipo.categoria == categoria
}

/** Minúsculas, sin espacios extremos y sin tildes: "  López " -> "lopez". */
fun normalizarTexto(texto: String): String =
    Normalizer.normalize(texto.trim().lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")

/** Aplica el filtro y la búsqueda por nombre (sin distinguir tildes ni mayúsculas). */
fun List<TrabajadorFaena>.filtrarAsistencia(
    filtro: FiltroAsistencia,
    busqueda: String
): List<TrabajadorFaena> {
    val consulta = normalizarTexto(busqueda)
    return filter { trabajador ->
        filtro.incluye(trabajador) &&
                (consulta.isEmpty() || normalizarTexto(trabajador.nombre).contains(consulta))
    }
}

fun List<Incidencia>.filtrarIncidencias(filtro: FiltroIncidencia): List<Incidencia> =
    filter(filtro::incluye)

/** Nombre corto del tipo de marca: "Entrada · 3 dic 2026 · 09:15". */
fun TipoMarca.etiquetaCorta(): String = when (this) {
    TipoMarca.ENTRADA -> "Entrada"
    TipoMarca.SALIDA -> "Salida"
    TipoMarca.ENTRADA_COLACION -> "Inicio colación"
    TipoMarca.SALIDA_COLACION -> "Término colación"
    TipoMarca.ENTRADA_HORAS_EXTRA -> "Inicio horas extra"
    TipoMarca.SALIDA_HORAS_EXTRA -> "Término horas extra"
}