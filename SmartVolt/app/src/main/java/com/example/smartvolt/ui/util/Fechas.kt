package com.example.smartvolt.ui.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Fecha larga para el encabezado, p. ej. "Jueves 3 de diciembre". */
fun fechaCabecera(): String =
    SimpleDateFormat("EEEE d 'de' MMMM", Locale("es")).format(Date())
        .replaceFirstChar { it.uppercase() }