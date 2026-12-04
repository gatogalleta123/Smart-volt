package com.example.smartvolt.model.domain

/** Filtro por estado de la marca en el Historial de asistencia. */
enum class FiltroEstadoMarca(val etiqueta: String, private val estado: EstadoMarca?) {
    TODOS("Todos los estados", null),
    VALIDADAS("Validadas", EstadoMarca.VALIDADA),
    POR_REVISAR("Por revisar", EstadoMarca.PENDIENTE);

    fun incluye(marca: MarcaPersonal): Boolean =
        estado == null || marca.marca.estado == estado
}

/** Aplica el filtro de trabajador (null = todos) y el de estado. */
fun List<MarcaPersonal>.filtrarMarcas(
    trabajadorId: String?,
    estado: FiltroEstadoMarca
): List<MarcaPersonal> = filter { marca ->
    (trabajadorId == null || marca.trabajadorId == trabajadorId) && estado.incluye(marca)
}