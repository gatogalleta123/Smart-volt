package com.example.smartvolt.model.domain

enum class CategoriaIncidencia { VALIDACION, UBICACION }

enum class TipoIncidencia(val titulo: String, val categoria: CategoriaIncidencia) {
    MARCA_SIN_VALIDACION("Marca pendiente de validación", CategoriaIncidencia.VALIDACION),
    UBICACION_FUERA_PERIMETRO("Ubicación fuera del perímetro", CategoriaIncidencia.UBICACION),
    UBICACION_SIMULADA("Ubicación simulada", CategoriaIncidencia.UBICACION),
    PRECISION_INSUFICIENTE("Precisión de ubicación insuficiente", CategoriaIncidencia.UBICACION),
    SIN_LECTURA_UBICACION("Sin lectura de ubicación", CategoriaIncidencia.UBICACION)
}

/** Marca pendiente de revisión manual por el supervisor. */
data class Incidencia(
    val id: String,
    val trabajadorId: String,
    val trabajadorNombre: String,
    val trabajadorCargo: String,
    val tipo: TipoIncidencia,
    val tipoMarca: TipoMarca,
    val fechaIso: String,
    val hora: String,
    val faena: String,
    val distanciaMetros: Int? = null,
    val precisionMetros: Int? = null
) {
    /** Texto explicativo para el detalle de la incidencia. */
    val descripcion: String
        get() = when (tipo) {
            TipoIncidencia.UBICACION_FUERA_PERIMETRO ->
                "La marca se registró a ${distanciaMetros ?: "?"} m del límite definido. " +
                        "Requiere contrastar la ubicación con el registro de terreno."
            TipoIncidencia.MARCA_SIN_VALIDACION ->
                "La marca aún no tiene una validación asociada. " +
                        "Revisa los antecedentes del registro antes de continuar."
            TipoIncidencia.UBICACION_SIMULADA ->
                "Se detectó un indicador de ubicación simulada en el dispositivo. " +
                        "Contrasta esta señal con los antecedentes de la marca."
            TipoIncidencia.PRECISION_INSUFICIENTE ->
                "La precisión informada fue de ${precisionMetros ?: "?"} m y no " +
                        "permite verificar la posición dentro de la faena."
            TipoIncidencia.SIN_LECTURA_UBICACION ->
                "No se recibió una lectura de ubicación al registrar la entrada. " +
                        "Revisa los antecedentes disponibles."
        }
}