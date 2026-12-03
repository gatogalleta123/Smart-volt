package com.example.smartvolt.ui.components.personal

import androidx.compose.ui.graphics.Color
import com.example.smartvolt.model.domain.EstadoPresencia
import com.example.smartvolt.model.domain.TrabajadorFaena
import com.example.smartvolt.ui.theme.Advertencia
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.Exito

/** Estado que se muestra en la fila de un trabajador. */
enum class EstadoVisibleTrabajador(val etiqueta: String, val color: Color) {
    PRESENTE("Presente", Exito),
    FALTANTE("Faltante", Error),
    PENDIENTE("Pendiente", Advertencia)
}

/** Pantalla Personal: solo presencia. */
fun TrabajadorFaena.estadoEnPersonal(): EstadoVisibleTrabajador =
    if (presencia == EstadoPresencia.PRESENTE) EstadoVisibleTrabajador.PRESENTE
    else EstadoVisibleTrabajador.FALTANTE

/** Pantalla Asistencia: una marca por revisar prevalece sobre la presencia. */
fun TrabajadorFaena.estadoEnAsistencia(): EstadoVisibleTrabajador = when {
    requiereRevision -> EstadoVisibleTrabajador.PENDIENTE
    presencia == EstadoPresencia.PRESENTE -> EstadoVisibleTrabajador.PRESENTE
    else -> EstadoVisibleTrabajador.FALTANTE
}

/** "Operario · 09:00" o "Electricista · Sin entrada". */
fun TrabajadorFaena.subtituloPersonal(): String =
    "$cargo · ${horaEntrada ?: "Sin entrada"}"

/** "Operario · Entrada 09:00" o "Electricista · Sin entrada". */
fun TrabajadorFaena.subtituloAsistencia(): String =
    "$cargo · ${horaEntrada?.let { "Entrada $it" } ?: "Sin entrada"}"