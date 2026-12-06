package com.example.smartvolt.model.navigation

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

/** Rutas del rol Administrador (NavHost interno de MainAdminContainerView). */
sealed class DestinosAdmin(val ruta: String) {

    // Sub-pantallas de Asistencia
    object DetalleTrabajador : DestinosAdmin("admin_trabajador/{id}") {
        fun conId(id: String) = "admin_trabajador/${Uri.encode(id)}"
    }
    object HistorialMarcas : DestinosAdmin("admin_historial/{id}") {
        fun conId(id: String) = "admin_historial/${Uri.encode(id)}"
    }
    object UbicacionMarca : DestinosAdmin("admin_ubicacion/{id}") {
        fun conId(id: String) = "admin_ubicacion/${Uri.encode(id)}"
    }
    object HorasExtra : DestinosAdmin("admin_horas_extra")

    // Sub-pantallas de Gestión
    object Usuarios : DestinosAdmin("admin_usuarios")
    object FormUsuario : DestinosAdmin("admin_usuario_form?id={id}") {
        fun nuevo() = "admin_usuario_form"
        fun editar(id: String) = "admin_usuario_form?id=${Uri.encode(id)}"
    }
    object Faenas : DestinosAdmin("admin_faenas")
    object FormFaena : DestinosAdmin("admin_faena_form?id={id}") {
        fun nueva() = "admin_faena_form"
        fun editar(id: String) = "admin_faena_form?id=${Uri.encode(id)}"
    }
    object Remuneraciones : DestinosAdmin("admin_remuneraciones")
    object Avisos : DestinosAdmin("admin_avisos")
    object EnviarAviso : DestinosAdmin("admin_enviar_aviso")

    // Pestañas de la barra inferior
    sealed class Inferior(
        ruta: String,
        val etiqueta: String,
        val icono: ImageVector
    ) : DestinosAdmin(ruta) {
        object Inicio : Inferior("admin_inicio", "Inicio", Icons.Filled.Home)
        object Asistencia : Inferior("admin_asistencia", "Asistencia", Icons.Filled.CalendarMonth)
        object Solicitudes : Inferior("admin_solicitudes", "Solicitudes", Icons.AutoMirrored.Filled.Assignment)
        object Gestion : Inferior("admin_gestion", "Gestión", Icons.Filled.Business)
        object Perfil : Inferior("admin_perfil", "Perfil", Icons.Filled.Person)
    }
}

val destinosAdminInferiores = listOf(
    DestinosAdmin.Inferior.Inicio,
    DestinosAdmin.Inferior.Asistencia,
    DestinosAdmin.Inferior.Solicitudes,
    DestinosAdmin.Inferior.Gestion,
    DestinosAdmin.Inferior.Perfil
)

/** Pestaña que debe resaltarse según la ruta actual (incluye sub-pantallas). */
fun pestanaDeRuta(ruta: String?): DestinosAdmin.Inferior? = when {
    ruta == null -> null
    ruta.startsWith("admin_inicio") -> DestinosAdmin.Inferior.Inicio
    ruta.startsWith("admin_asistencia") || ruta.startsWith("admin_trabajador") ||
        ruta.startsWith("admin_historial") || ruta.startsWith("admin_ubicacion") ||
        ruta.startsWith("admin_horas_extra") -> DestinosAdmin.Inferior.Asistencia
    ruta.startsWith("admin_solicitudes") -> DestinosAdmin.Inferior.Solicitudes
    ruta.startsWith("admin_perfil") -> DestinosAdmin.Inferior.Perfil
    ruta.startsWith("admin_") -> DestinosAdmin.Inferior.Gestion
    else -> null
}
