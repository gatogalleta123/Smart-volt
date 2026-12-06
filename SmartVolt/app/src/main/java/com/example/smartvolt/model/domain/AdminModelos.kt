package com.example.smartvolt.model.domain

// =====================================================================
// Modelos de dominio del administrador.
// Los modelos de respuesta reflejan los DTO de Spring Boot; los cuerpos que difieren
// del modelo de dominio se traducen en model/remote.
// =====================================================================

// ---------- Marcas / asistencia ----------

/** Estado visual de una marca en las listas del administrador. */
enum class EstadoMarcaAdmin(val etiqueta: String, val simbolo: String) {
    VALIDADA("Validada", "✓"),
    MANUAL("Manual", "✓"),
    PENDIENTE("Pendiente", "!"),
    SIN_ENTRADA("Sin entrada", "✗"),
    SIN_REGISTRAR("Sin registrar", "✗"),
    ANULADA("Anulada", "✗")
}

data class MarcaAdmin(
    val id: String,
    val titulo: String,
    val fecha: String,
    val faena: String,
    val hora: String?,
    val estado: EstadoMarcaAdmin
)

data class TrabajadorAsistencia(
    val id: String,
    val nombre: String,
    val cargo: String,
    val faena: String,
    val hora: String?,
    val estado: EstadoMarcaAdmin
) {
    val presente: Boolean get() = hora != null
}

enum class FiltroAsistenciaAdmin(val etiqueta: String) {
    TODOS("Todos"),
    PRESENTES("Presentes"),
    FALTANTES("Faltantes"),
    PENDIENTES("Pendientes");

    fun acepta(t: TrabajadorAsistencia): Boolean = when (this) {
        TODOS -> true
        PRESENTES -> t.presente
        FALTANTES -> !t.presente
        PENDIENTES -> t.estado == EstadoMarcaAdmin.PENDIENTE
    }
}

/** Fila del popup "Asistencias de diciembre". */
data class AsistenciaMesItem(
    val nombre: String,
    val detalle: String,
    val hora: String?,
    val estado: EstadoMarcaAdmin
)

data class AsistenciaDia(
    val turno: String,
    val faena: FaenaAdmin,
    val trabajadores: List<TrabajadorAsistencia>,
    val diasConAsistencia: Set<Int>,
    val asistenciasMes: List<AsistenciaMesItem>,
    val totalAsistenciasMes: Int,
    val notaDiasAnteriores: String
)

data class ResumenJornadaItem(val etiqueta: String, val valor: String)

data class DetalleTrabajador(
    val id: String,
    val nombre: String,
    val cargo: String,
    val codigo: String,
    val faena: String,
    val resumen: List<ResumenJornadaItem>,
    val marcas: List<MarcaAdmin>,
    val registroManual: String?
)

data class HistorialMarcas(
    val trabajador: String,
    val cargo: String,
    val faena: String,
    val marcas: List<MarcaAdmin>,
    val anulacion: String?,
    val motivo: String?
)

data class UbicacionMarca(
    val titulo: String,
    val faena: FaenaAdmin,
    val registro: String
)

// ---------- Horas extra ----------

data class JornadaExtraAdmin(
    val id: String,
    val trabajador: String,
    val resumen: String,
    val aprobada: Boolean,
    val marca: MarcaAdmin
)

data class ResumenHorasExtra(
    val periodo: String,
    val faena: FaenaAdmin,
    val totalHoras: Int,
    val jornadas: List<JornadaExtraAdmin>
) {
    val aprobadas: Int get() = jornadas.count { it.aprobada }
    val pendientes: Int get() = jornadas.count { !it.aprobada }
}

// ---------- Inicio ----------

data class ResumenInicioAdmin(
    val nombreAdmin: String,
    val asistidosHoy: Int,
    val ausentes: Int,
    val solicitudesPendientes: Int,
    val ultimoAviso: AvisoAdmin?,
    val faenaNombre: String,
    val presentes: Int,
    val sinEntrada: Int
) {
    val porcentaje: Float
        get() {
            val total = presentes + sinEntrada
            return if (total > 0) presentes.toFloat() / total else 0f
        }
}

// ---------- Solicitudes de corrección ----------

enum class TipoSolicitud(val etiqueta: String) {
    OLVIDO_SALIDA("Olvido de salida"),
    MARCA_INDEBIDA("Marca indebida")
}

enum class EstadoSolicitud(val etiqueta: String) {
    PENDIENTE("Pendiente"),
    APROBADA("Aprobada"),
    RECHAZADA("Rechazada")
}

enum class FiltroSolicitud(val etiqueta: String, val estado: EstadoSolicitud?) {
    PENDIENTES("Pendientes", EstadoSolicitud.PENDIENTE),
    APROBADAS("Aprobadas", EstadoSolicitud.APROBADA),
    RECHAZADAS("Rechazadas", EstadoSolicitud.RECHAZADA),
    TODAS("Todas", null)
}

data class SolicitudCorreccion(
    val id: String,
    val tipo: TipoSolicitud,
    val estado: EstadoSolicitud,
    val trabajador: String,
    val cargo: String,
    val faena: String,
    val marca: MarcaAdmin?,
    val descripcion: String,
    val solicitadoPor: String,
    val motivoRechazo: String? = null,
    val resolucion: String? = null
)

// ---------- Usuarios ----------

enum class FiltroUsuario(val etiqueta: String) {
    TODOS("Todos"),
    TRABAJADORES("Trabajadores"),
    SUPERVISORES("Supervisores"),
    INACTIVOS("Inactivos");

    fun acepta(u: UsuarioAdmin): Boolean = when (this) {
        TODOS -> true
        TRABAJADORES -> u.activo && u.rol == RolUsuario.TRABAJADOR
        SUPERVISORES -> u.activo && u.rol == RolUsuario.SUPERVISOR
        INACTIVOS -> !u.activo
    }
}

data class UsuarioAdmin(
    val id: String,
    val nombre: String,
    val rut: String,
    val correo: String,
    val cargo: String,
    val rol: RolUsuario,
    val faena: String,
    val activo: Boolean = true
) {
    fun aFormulario() = FormularioUsuario(nombre, rut, correo, cargo, faena, rol)
}

/** Datos que el administrador escribe en "Agregar/Editar usuario". */
data class FormularioUsuario(
    val nombre: String = "",
    val rut: String = "",
    val correo: String = "",
    val cargo: String = "",
    val faena: String = "",
    val rol: RolUsuario? = null
)

// ---------- Faenas ----------

data class FaenaAdmin(
    val id: String,
    val nombre: String,
    val direccion: String,
    val radioMetros: Int,
    val supervisor: String,
    val trabajadoresAsignados: Int = 0,
    val activa: Boolean = true,
    val latCentro: Double? = null,
    val lonCentro: Double? = null
) {
    val resumen: String get() = "$direccion · Radio $radioMetros m"
    fun aFormulario() = FormularioFaena(
        nombre = nombre,
        direccion = direccion,
        supervisor = supervisor,
        radio = radioMetros.toString(),
        latitud = latCentro?.toString().orEmpty(),
        longitud = lonCentro?.toString().orEmpty()
    )
}

data class FormularioFaena(
    val nombre: String = "",
    val direccion: String = "",
    val supervisor: String = "",
    val radio: String = "150",
    val latitud: String = "",
    val longitud: String = ""
)

// ---------- Remuneraciones (solo lectura) ----------

data class RemuneracionTrabajador(
    val nombre: String,
    val cargo: String,
    val bruto: Long,
    val liquido: Long
)

data class ResumenRemuneraciones(
    val periodo: String,
    val totalBruto: Long,
    val totalLiquido: Long,
    val detalle: List<RemuneracionTrabajador>
)

// ---------- Avisos ----------

data class AvisoAdmin(
    val id: String,
    val titulo: String,
    val mensaje: String,
    val autor: String,
    val cuando: String
)

data class FormularioAviso(
    val destinatario: String = "",
    val titulo: String = "",
    val mensaje: String = ""
)

/** Catálogos fijos del MVP (más adelante pueden venir del backend). */
object OpcionesAdmin {
    val CARGOS = listOf(
        "Operario", "Albañil", "Electricista", "Soldador",
        "Maestro eléctrico", "Supervisor", "Prevencionista de riesgos"
    )
}
