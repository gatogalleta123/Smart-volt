package com.example.smartvolt.model.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.ui.graphics.vector.ImageVector

/** Rutas del contenedor del supervisor (independientes de las del trabajador). */
sealed class DestinosSupervisor(val ruta: String) {

    object QrFaena : DestinosSupervisor("sup_qr_faena")

    /** Pantalla apilada (sin barra inferior). Recibe el id del trabajador. */
    object DetalleTrabajador : DestinosSupervisor("sup_trabajador/{trabajadorId}") {
        const val ARG_ID = "trabajadorId"
        fun crearRuta(trabajadorId: String) = "sup_trabajador/$trabajadorId"
    }

    object RevisionesPendientes : DestinosSupervisor("sup_revisiones")
    object Historial : DestinosSupervisor("sup_historial")
    // Pestañas de la barra inferior
    sealed class Inferior(
        ruta: String,
        val etiqueta: String,
        val icono: ImageVector
    ) : DestinosSupervisor(ruta) {
        object Inicio : Inferior("sup_inicio", "Inicio", Icons.Filled.Home)
        object Solicitudes : Inferior("sup_solicitudes", "Solicitudes", Icons.AutoMirrored.Filled.Assignment)
        object Marcaje : Inferior("sup_marcaje", "Marcaje", Icons.Filled.AccessTimeFilled)
        object Asistencia : Inferior("sup_asistencia", "Asistencia", Icons.Filled.CalendarMonth)
        object Avisos : Inferior("sup_avisos", "Avisos", Icons.Filled.Notifications)
        /** Pantallas apiladas (sin barra inferior). */

    }
}

val destinosInferioresSupervisor = listOf(
    DestinosSupervisor.Inferior.Inicio,
    DestinosSupervisor.Inferior.Solicitudes,
    DestinosSupervisor.Inferior.Marcaje,
    DestinosSupervisor.Inferior.Asistencia,
    DestinosSupervisor.Inferior.Avisos
)

/** Rutas donde se muestra la barra inferior. Las pantallas de detalle la ocultan. */
val rutasConBarraSupervisor: Set<String> = destinosInferioresSupervisor.map { it.ruta }.toSet()