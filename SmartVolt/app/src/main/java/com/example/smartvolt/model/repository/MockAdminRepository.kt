package com.example.smartvolt.model.repository

import com.example.smartvolt.model.domain.*
import kotlinx.coroutines.delay
import java.io.IOException
import java.util.Calendar

/** Datos sintéticos que replican el mockup. Mismo contrato que tendrá el backend. */
class MockAdminRepository(private val latenciaMs: Long = 350L) : AdminRepository {

    /** true = todas las llamadas lanzan IOException (para probar el estado "Sin conexión"). */
    @Volatile
    var simularSinConexion: Boolean = false

    private suspend fun red() {
        delay(latenciaMs)
        if (simularSinConexion) throw IOException("Sin conexión (simulado)")
    }

    private val hoy get() = FormatoAdmin.fechaCorta()
    private val perfil = DatosAdmin()
    private val admin = "Admin Ejemplo"

    private val faenas = mutableListOf(
        FaenaAdmin(
            id = "F-1",
            nombre = "Faena Los Aromos",
            direccion = "Camino Los Aromos 450",
            radioMetros = 250,
            supervisor = "Andrés Morales",
            trabajadoresAsignados = 6,
            latCentro = -33.2011,
            lonCentro = -70.6724
        )
    )

    private val usuarios = mutableListOf(
        UsuarioAdmin("U-1", "Juan Pérez", "11.111.111-1", "juan.perez@example.com", "Operario", RolUsuario.TRABAJADOR, "Faena Los Aromos"),
        UsuarioAdmin("U-2", "María Gómez", "22.222.222-2", "maria.gomez@example.com", "Supervisora", RolUsuario.SUPERVISOR, "Faena Los Aromos"),
        UsuarioAdmin("U-3", "Carlos López", "33.333.333-3", "carlos.lopez@example.com", "Albañil", RolUsuario.TRABAJADOR, "Faena Los Aromos"),
        UsuarioAdmin("U-4", "Ana Torres", "44.444.444-4", "ana.torres@example.com", "Electricista", RolUsuario.TRABAJADOR, "Faena Los Aromos"),
        UsuarioAdmin("U-5", "Pedro Rojas", "55.555.555-5", "pedro.rojas@example.com", "Soldador", RolUsuario.TRABAJADOR, "Faena Los Aromos"),
        UsuarioAdmin("U-6", "Luis Muñoz", "66.666.666-6", "luis.munoz@example.com", "Maestro eléctrico", RolUsuario.TRABAJADOR, "Faena Los Aromos"),
        UsuarioAdmin("U-7", admin, "77.777.777-7", "admin@smartvolt.cl", "Administrador de Obra", RolUsuario.ADMINISTRADOR, "Faena Los Aromos")
    )

    /** Marca de entrada de hoy por usuario: hora y estado. */
    private val marcasHoy = mapOf(
        "U-1" to ("08:30" to EstadoMarcaAdmin.VALIDADA),
        "U-2" to ("08:30" to EstadoMarcaAdmin.VALIDADA),
        "U-3" to ("08:30" to EstadoMarcaAdmin.PENDIENTE),
        "U-5" to ("08:30" to EstadoMarcaAdmin.VALIDADA),
        "U-6" to ("08:30" to EstadoMarcaAdmin.VALIDADA)
    )

    private val marcasIndex = mutableMapOf<String, Pair<String, MarcaAdmin>>()

    private fun marca(id: String, titulo: String, hora: String?, estado: EstadoMarcaAdmin) =
        MarcaAdmin(id, titulo, hoy, "Los Aromos", hora, estado)

    private val solicitudes = mutableListOf(
        SolicitudCorreccion(
            "S-1", TipoSolicitud.OLVIDO_SALIDA, EstadoSolicitud.PENDIENTE, "Juan Pérez", "Operario", "Faena Los Aromos",
            marca("MS-1", "Salida sin registrar", null, EstadoMarcaAdmin.SIN_REGISTRAR),
            "El trabajador finalizó su turno a las 17:00 y olvidó registrar su salida en el tótem.",
            "Andrés Morales · $hoy"
        ),
        SolicitudCorreccion(
            "S-2", TipoSolicitud.MARCA_INDEBIDA, EstadoSolicitud.PENDIENTE, "Carlos López", "Albañil", "Faena Los Aromos",
            marca("MS-2", "Entrada duplicada", "08:30", EstadoMarcaAdmin.PENDIENTE),
            "Se registró una entrada duplicada durante el ingreso a la faena. Se solicita anular la marca duplicada.",
            "Andrés Morales · $hoy"
        ),
        SolicitudCorreccion(
            "S-3", TipoSolicitud.OLVIDO_SALIDA, EstadoSolicitud.PENDIENTE, "María Gómez", "Supervisora", "Faena Los Aromos",
            marca("MS-3", "Salida sin registrar", null, EstadoMarcaAdmin.SIN_REGISTRAR),
            "La trabajadora finalizó su turno a las 17:00 y olvidó registrar su salida en el tótem.",
            "Andrés Morales · $hoy"
        ),
        SolicitudCorreccion(
            "S-4", TipoSolicitud.OLVIDO_SALIDA, EstadoSolicitud.APROBADA, "Pedro Rojas", "Soldador", "Faena Los Aromos",
            marca("MS-4", "Salida de corrección", "17:00", EstadoMarcaAdmin.MANUAL),
            "El trabajador finalizó su turno a las 17:00 y olvidó registrar su salida en el tótem.",
            "Andrés Morales · $hoy",
            resolucion = "Aprobado por $admin · $hoy, 17:30"
        ),
        SolicitudCorreccion(
            "S-5", TipoSolicitud.OLVIDO_SALIDA, EstadoSolicitud.RECHAZADA, "Luis Muñoz", "Maestro eléctrico", "Faena Los Aromos",
            marca("MS-5", "Salida sin registrar", null, EstadoMarcaAdmin.SIN_REGISTRAR),
            "El trabajador finalizó su turno a las 17:00 y olvidó registrar su salida en el tótem.",
            "Andrés Morales · $hoy",
            motivoRechazo = "No hay antecedentes suficientes para respaldar la salida solicitada.",
            resolucion = "Rechazado por $admin · $hoy, 17:30"
        )
    )

    private val avisos = mutableListOf(
        AvisoAdmin("A-2", "Colación del turno", "La colación dura 30 minutos. Recuerda registrar el inicio y el término.", admin, "Hoy, 12:30"),
        AvisoAdmin("A-1", "Coordinación de jornada", "Recuerda validar tu presencia en el tótem al iniciar y terminar tu turno.", admin, "Hoy, 08:00")
    )

    private fun trabajadoresDeObra() = usuarios.filter { it.rol != RolUsuario.ADMINISTRADOR && it.activo }

    // ---------- Perfil / Inicio ----------

    override suspend fun obtenerPerfil(): DatosAdmin { red(); return perfil }

    override suspend fun obtenerResumenInicio(): ResumenInicioAdmin? {
        red()
        val trabajadores = trabajadoresDeObra()
        val presentes = trabajadores.count { marcasHoy.containsKey(it.id) }
        return ResumenInicioAdmin(
            nombreAdmin = perfil.primerNombre,
            asistidosHoy = presentes,
            ausentes = trabajadores.size - presentes,
            solicitudesPendientes = solicitudes.count { it.estado == EstadoSolicitud.PENDIENTE },
            ultimoAviso = avisos.firstOrNull(),
            faenaNombre = faenas.first().nombre,
            presentes = presentes,
            sinEntrada = trabajadores.size - presentes
        )
    }

    // ---------- Asistencia ----------

    override suspend fun obtenerAsistenciaHoy(): AsistenciaDia? {
        red()
        val trabajadores = trabajadoresDeObra().map { u ->
            val (hora, estado) = marcasHoy[u.id] ?: (null to EstadoMarcaAdmin.SIN_ENTRADA)
            TrabajadorAsistencia(u.id, u.nombre, u.cargo, "Los Aromos", hora, estado)
        }
        val cal = Calendar.getInstance()
        val dias = (1..cal.get(Calendar.DAY_OF_MONTH)).filter { d ->
            val c = (cal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, d) }
            c.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY && c.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY
        }.toSet()
        return AsistenciaDia(
            turno = "08:30–17:00",
            faena = faenas.first(),
            trabajadores = trabajadores,
            diasConAsistencia = dias,
            asistenciasMes = trabajadores.filter { it.presente }
                .map { AsistenciaMesItem(it.nombre, "$hoy · Entrada", it.hora, it.estado) },
            totalAsistenciasMes = 15,
            notaDiasAnteriores = "Días anteriores · 10 asistencias registradas"
        )
    }

    override suspend fun obtenerDetalleTrabajador(idTrabajador: String): DetalleTrabajador? {
        red()
        val u = usuarios.find { it.id == idTrabajador } ?: return null
        val (hora, estado) = marcasHoy[u.id] ?: (null to EstadoMarcaAdmin.SIN_ENTRADA)
        val base = when {
            hora == null -> emptyList()
            u.id == "U-1" -> listOf(
                "Entrada" to "08:30", "Colación" to "13:00", "Fin de colación" to "13:30", "Salida" to "17:00"
            ).map { (t, h) -> Triple(t, h, EstadoMarcaAdmin.VALIDADA) }
            else -> listOf(Triple("Entrada", hora, estado))
        }
        val marcas = base.mapIndexed { i, (t, h, e) -> marca("M-${u.id}-$i", t, h, e) }
        marcas.forEach { marcasIndex[it.id] = u.nombre to it }
        val resumen = if (u.id == "U-1") listOf(
            ResumenJornadaItem("Entrada validada", "08:30"),
            ResumenJornadaItem("Colación", "13:00–13:30"),
            ResumenJornadaItem("Salida manual", "17:00")
        ) else marcas.map { ResumenJornadaItem(it.titulo, it.hora ?: "—") }
        return DetalleTrabajador(
            id = u.id, nombre = u.nombre, cargo = u.cargo, codigo = "SV-00${u.id.removePrefix("U-")}",
            faena = faenas.first().nombre, resumen = resumen, marcas = marcas,
            registroManual = if (u.id == "U-1") "Registrado por $admin · $hoy, 17:30" else null
        )
    }

    override suspend fun obtenerHistorialMarcas(idTrabajador: String): HistorialMarcas? {
        red()
        val u = usuarios.find { it.id == idTrabajador } ?: return null
        if (u.id != "U-3") return HistorialMarcas(u.nombre, u.cargo, faenas.first().nombre, emptyList(), null, null)
        return HistorialMarcas(
            trabajador = u.nombre, cargo = u.cargo, faena = faenas.first().nombre,
            marcas = listOf(
                marca("H-1", "Entrada original", "08:30", EstadoMarcaAdmin.VALIDADA),
                marca("H-2", "Entrada duplicada", "08:30", EstadoMarcaAdmin.ANULADA)
            ),
            anulacion = "Anulación registrada por $admin · $hoy, 17:30",
            motivo = "Entrada duplicada. La marca original permanece visible en el historial."
        )
    }

    override suspend fun obtenerUbicacionMarca(idMarca: String): UbicacionMarca? {
        red()
        val (nombre, m) = marcasIndex[idMarca] ?: return null
        if (m.hora == null) return null
        return UbicacionMarca(
            titulo = "$nombre · ${m.titulo} ${m.hora}",
            faena = faenas.first(),
            registro = "Registrado por $nombre · $hoy, ${m.hora}"
        )
    }

    override suspend fun obtenerHorasExtra(periodo: String): ResumenHorasExtra? {
        red()
        if (periodo != FormatoAdmin.periodoApi(0)) return null   // demo: solo el mes actual tiene datos
        val datos = listOf(
            "Juan Pérez" to true, "María Gómez" to true, "Luis Muñoz" to true,
            "Pedro Rojas" to true, "Carlos López" to false, "Ana Torres" to false
        )
        val jornadas = datos.mapIndexed { i, (nombre, aprobada) ->
            JornadaExtraAdmin(
                id = "HE-$i", trabajador = nombre, resumen = "$hoy · 17:00–19:00 · 2 h", aprobada = aprobada,
                marca = marca("MHE-$i", "Salida de horas extra", "19:00",
                    if (aprobada) EstadoMarcaAdmin.VALIDADA else EstadoMarcaAdmin.PENDIENTE)
            )
        }
        return ResumenHorasExtra(FormatoAdmin.periodoATexto(periodo), faenas.first(), jornadas.size * 2, jornadas)
    }

    // ---------- Solicitudes ----------

    override suspend fun obtenerSolicitudes(): List<SolicitudCorreccion> { red(); return solicitudes.toList() }

    private fun resolver(id: String, cambio: (SolicitudCorreccion) -> SolicitudCorreccion) {
        val i = solicitudes.indexOfFirst { it.id == id }
        if (i < 0) throw ReglaNegocioException("Solicitud no encontrada", "La solicitud ya no existe.")
        if (solicitudes[i].estado != EstadoSolicitud.PENDIENTE)
            throw ReglaNegocioException("Solicitud resuelta", "Esta solicitud ya fue resuelta.")
        solicitudes[i] = cambio(solicitudes[i])
    }

    override suspend fun aprobarSolicitud(idSolicitud: String) {
        red()
        resolver(idSolicitud) { s ->
            val marca = s.marca?.let {
                if (s.tipo == TipoSolicitud.OLVIDO_SALIDA)
                    it.copy(titulo = "Salida de corrección", hora = "17:00", estado = EstadoMarcaAdmin.MANUAL)
                else it.copy(estado = EstadoMarcaAdmin.ANULADA)
            }
            s.copy(estado = EstadoSolicitud.APROBADA, marca = marca,
                resolucion = "Aprobado por $admin · $hoy, ${FormatoAdmin.hora()}")
        }
    }

    override suspend fun rechazarSolicitud(idSolicitud: String, motivo: String) {
        red()
        resolver(idSolicitud) { s ->
            s.copy(estado = EstadoSolicitud.RECHAZADA, motivoRechazo = motivo.trim(),
                resolucion = "Rechazado por $admin · $hoy, ${FormatoAdmin.hora()}")
        }
    }

    // ---------- Usuarios ----------

    override suspend fun obtenerUsuarios(): List<UsuarioAdmin> { red(); return usuarios.toList() }
    override suspend fun obtenerUsuario(id: String): UsuarioAdmin? { red(); return usuarios.find { it.id == id } }

    override suspend fun crearUsuario(formulario: FormularioUsuario) {
        red()
        if (usuarios.any { it.rut.filter { c -> c.isLetterOrDigit() } == formulario.rut.filter { c -> c.isLetterOrDigit() } ||
                    it.correo.equals(formulario.correo.trim(), true) })
            throw ReglaNegocioException("No se pudo crear el usuario", "Ya existe un usuario con ese RUT o correo.")
        usuarios.add(
            UsuarioAdmin("U-${System.currentTimeMillis()}", formulario.nombre.trim(), formulario.rut.trim(),
                formulario.correo.trim(), formulario.cargo, formulario.rol ?: RolUsuario.TRABAJADOR, formulario.faena)
        )
    }

    override suspend fun actualizarUsuario(id: String, formulario: FormularioUsuario) {
        red()
        val i = usuarios.indexOfFirst { it.id == id }
        if (i < 0) throw ReglaNegocioException("Usuario no encontrado", "El usuario ya no existe.")
        usuarios[i] = usuarios[i].copy(
            nombre = formulario.nombre.trim(), cargo = formulario.cargo,
            faena = formulario.faena, rol = formulario.rol ?: usuarios[i].rol
        )
    }

    override suspend fun desactivarUsuario(id: String) {
        red()
        val i = usuarios.indexOfFirst { it.id == id }
        if (i >= 0) usuarios[i] = usuarios[i].copy(activo = false)
    }

    // ---------- Faenas ----------

    override suspend fun obtenerFaenas(): List<FaenaAdmin> { red(); return faenas.filter { it.activa } }
    override suspend fun obtenerFaena(id: String): FaenaAdmin? { red(); return faenas.find { it.id == id } }
    override suspend fun obtenerSupervisores(): List<String> { red(); return listOf("Andrés Morales", "María Gómez") }

    override suspend fun guardarFaena(id: String?, formulario: FormularioFaena) {
        red()
        val radio = formulario.radio.trim().toInt()
        if (id == null) {
            faenas.add(FaenaAdmin("F-${System.currentTimeMillis()}", formulario.nombre.trim(),
                formulario.direccion.trim(), radio, formulario.supervisor,
                latCentro = formulario.latitud.toDouble(), lonCentro = formulario.longitud.toDouble()))
        } else {
            val i = faenas.indexOfFirst { it.id == id }
            if (i >= 0) faenas[i] = faenas[i].copy(nombre = formulario.nombre.trim(),
                direccion = formulario.direccion.trim(), radioMetros = radio, supervisor = formulario.supervisor,
                latCentro = formulario.latitud.toDouble(), lonCentro = formulario.longitud.toDouble())
        }
    }

    override suspend fun desactivarFaena(id: String) {
        red()
        val i = faenas.indexOfFirst { it.id == id }
        if (i < 0) return
        if (faenas[i].trabajadoresAsignados > 0) throw ReglaNegocioException(
            "No se puede eliminar",
            "No se puede eliminar una faena con trabajadores asignados. Desasigna a sus trabajadores antes de continuar."
        )
        faenas[i] = faenas[i].copy(activa = false)
    }

    // ---------- Remuneraciones ----------

    override suspend fun obtenerRemuneraciones(periodo: String): ResumenRemuneraciones? {
        red()
        if (periodo != FormatoAdmin.periodoApi(0) && periodo != FormatoAdmin.periodoApi(1)) return null
        val detalle = trabajadoresDeObra().map { RemuneracionTrabajador(it.nombre, it.cargo, 900_000L, 720_000L) }
        return ResumenRemuneraciones(
            FormatoAdmin.periodoATexto(periodo), detalle.sumOf { it.bruto }, detalle.sumOf { it.liquido }, detalle
        )
    }

    // ---------- Avisos ----------

    override suspend fun obtenerAvisos(): List<AvisoAdmin> { red(); return avisos.toList() }

    override suspend fun enviarAviso(formulario: FormularioAviso) {
        red()
        avisos.add(0, AvisoAdmin("A-${System.currentTimeMillis()}", formulario.titulo.trim(),
            formulario.mensaje.trim(), admin, "Hoy, ${FormatoAdmin.hora()}"))
    }
}
