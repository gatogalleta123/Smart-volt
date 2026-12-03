package com.example.smartvolt.model.repository.supervisor.mock

import com.example.smartvolt.geo.Perimetro
import com.example.smartvolt.model.domain.CategoriaNotificacion
import com.example.smartvolt.model.domain.EstadoMarca
import com.example.smartvolt.model.domain.EstadoPresencia
import com.example.smartvolt.model.domain.Faena
import com.example.smartvolt.model.domain.Incidencia
import com.example.smartvolt.model.domain.MarcaPersonal
import com.example.smartvolt.model.domain.Notificacion
import com.example.smartvolt.model.domain.RegistroMarca
import com.example.smartvolt.model.domain.Supervisor
import com.example.smartvolt.model.domain.TipoIncidencia
import com.example.smartvolt.model.domain.TipoMarca
import com.example.smartvolt.model.domain.TrabajadorFaena

/** Datos sintéticos del supervisor. No contienen personas ni ubicaciones reales. */
object DatosMockSupervisor {

    const val FECHA_HOY = "2026-12-03"
    const val FECHA_AYER = "2026-12-02"
    const val LATENCIA_MS = 300L

    private const val FAENA_ID = "FAE-001"
    private const val LAT_CENTRO = -33.4489
    private const val LON_CENTRO = -70.6693

    val faena = Faena(
        id = FAENA_ID,
        nombre = "Faena Los Aromos",
        direccion = "Av. Central 1200 · Dirección ficticia",
        nombreSupervisor = "Andrés Morales",
        perimetro = Perimetro("Faena Los Aromos", LAT_CENTRO, LON_CENTRO, 150.0)
    )

    val supervisor = Supervisor(
        id = "SUP-001",
        nombre = "Andrés Morales",
        cargo = "Supervisor de obra · SmartVolt",
        faena = faena
    )

    private fun presente(
        n: Int, nombre: String, cargo: String, entrada: String, revision: Boolean = false
    ) = TrabajadorFaena(
        id = "SV-%03d".format(n), nombre = nombre, cargo = cargo, faenaId = FAENA_ID,
        horaEntrada = entrada, presencia = EstadoPresencia.PRESENTE, requiereRevision = revision
    )

    private fun faltante(n: Int, nombre: String, cargo: String) = TrabajadorFaena(
        id = "SV-%03d".format(n), nombre = nombre, cargo = cargo, faenaId = FAENA_ID,
        presencia = EstadoPresencia.FALTANTE
    )

    /** 15 asignados: 12 presentes, 3 faltantes y 5 con marca por revisar. */
    val personal: List<TrabajadorFaena> = listOf(
        presente(1, "Juan Pérez", "Operario", "09:00"),
        presente(2, "María Gómez", "Supervisora", "08:45"),
        presente(3, "Carlos López", "Albañil", "09:15", revision = true),
        faltante(4, "Ana Torres", "Electricista"),
        presente(5, "Pedro Rojas", "Soldador", "08:50", revision = true),
        presente(6, "Luis Muñoz", "Maestro eléctrico", "08:40", revision = true),
        presente(7, "Sofía Díaz", "Prevencionista", "08:35", revision = true),
        presente(8, "Diego Silva", "Jornal", "08:30", revision = true),
        presente(9, "Roberto Fuentes", "Operador de maquinaria", "08:20"),
        presente(10, "Camila Vega", "Capataz", "08:10"),
        presente(11, "Felipe Araya", "Carpintero", "08:25"),
        presente(12, "Valentina Soto", "Topógrafa", "08:55"),
        presente(13, "Marcelo Núñez", "Gruista", "08:48"),
        faltante(14, "Héctor Bravo", "Jornal"),
        faltante(15, "Patricia Rivas", "Albañil")
    )

    /** Coordenadas ficticias: dentro del perímetro, salvo Carlos López (fuera, ~330 m). */
    private fun coordenadasDe(t: TrabajadorFaena): Pair<Double, Double> {
        if (t.id == "SV-003") return (LAT_CENTRO + 0.003) to LON_CENTRO
        val desplazamiento = (t.id.takeLast(3).toInt() % 5) * 0.0002
        return (LAT_CENTRO + desplazamiento) to (LON_CENTRO + desplazamiento)
    }

    private fun marcaDeHoy(t: TrabajadorFaena): MarcaPersonal? = t.horaEntrada?.let { hora ->
        val (lat, lon) = coordenadasDe(t)
        MarcaPersonal(
            trabajadorId = t.id,
            trabajadorNombre = t.nombre,
            fechaIso = FECHA_HOY,
            marca = RegistroMarca(
                id = "M-${t.id}-1203-E",
                tipo = TipoMarca.ENTRADA,
                hora = hora,
                fecha = "3 dic 2026",
                ubicacionFaena = faena.nombre,
                estado = if (t.requiereRevision) EstadoMarca.PENDIENTE else EstadoMarca.VALIDADA
            ),
            latitud = lat,
            longitud = lon
        )
    }

    /** Marcas de hoy de todo el personal que ya marcó entrada. */
    val marcasDeHoy: List<MarcaPersonal> = personal.mapNotNull(::marcaDeHoy)

    private fun marcaDeAyerDeJuan(sufijo: String, tipo: TipoMarca, hora: String) = MarcaPersonal(
        trabajadorId = "SV-001",
        trabajadorNombre = "Juan Pérez",
        fechaIso = FECHA_AYER,
        marca = RegistroMarca(
            id = "M-SV-001-1202-$sufijo",
            tipo = tipo,
            hora = hora,
            fecha = "2 dic 2026",
            ubicacionFaena = faena.nombre,
            estado = EstadoMarca.VALIDADA
        ),
        latitud = LAT_CENTRO,
        longitud = LON_CENTRO
    )

    /** Historial de marcas disponible por trabajador (hoy + jornada anterior de Juan Pérez). */
    val marcasHistoricas: List<MarcaPersonal> = marcasDeHoy + listOf(
        marcaDeAyerDeJuan("E", TipoMarca.ENTRADA, "08:55"),
        marcaDeAyerDeJuan("CI", TipoMarca.ENTRADA_COLACION, "13:00"),
        marcaDeAyerDeJuan("CT", TipoMarca.SALIDA_COLACION, "13:30"),
        marcaDeAyerDeJuan("S", TipoMarca.SALIDA, "17:30")
    )

    private fun incidencia(
        n: Int, trabajadorId: String, tipo: TipoIncidencia, hora: String,
        distancia: Int? = null, precision: Int? = null
    ): Incidencia {
        val t = personal.first { it.id == trabajadorId }
        return Incidencia(
            id = "SV-REV-%03d".format(n),
            trabajadorId = t.id,
            trabajadorNombre = t.nombre,
            trabajadorCargo = t.cargo,
            tipo = tipo,
            tipoMarca = TipoMarca.ENTRADA,
            fechaIso = FECHA_HOY,
            hora = hora,
            faena = faena.nombre,
            distanciaMetros = distancia,
            precisionMetros = precision
        )
    }

    val incidencias: List<Incidencia> = listOf(
        incidencia(1, "SV-003", TipoIncidencia.UBICACION_FUERA_PERIMETRO, "09:15", distancia = 180),
        incidencia(2, "SV-005", TipoIncidencia.MARCA_SIN_VALIDACION, "08:50"),
        incidencia(3, "SV-006", TipoIncidencia.UBICACION_SIMULADA, "08:40"),
        incidencia(4, "SV-007", TipoIncidencia.PRECISION_INSUFICIENTE, "08:35", precision = 140),
        incidencia(5, "SV-008", TipoIncidencia.SIN_LECTURA_UBICACION, "08:30")
    )

    val notificaciones: List<Notificacion> = listOf(
        Notificacion(
            "N-005", "Se guardó el registro de asistencia de hoy",
            "El registro de la jornada quedó guardado.",
            CategoriaNotificacion.ASISTENCIA, FECHA_HOY, "09:20", leida = false
        ),
        Notificacion(
            "N-004", "Se detectó una anomalía de ubicación",
            "Carlos López marcó fuera del perímetro de la faena.",
            CategoriaNotificacion.INCIDENCIAS, FECHA_HOY, "09:15", leida = false
        ),
        Notificacion(
            "N-003", "Juan Pérez registró su entrada",
            "Entrada validada en Faena Los Aromos.",
            CategoriaNotificacion.ASISTENCIA, FECHA_HOY, "09:00", leida = false
        ),
        Notificacion(
            "N-002", "Hay 3 marcas pendientes de revisión",
            "Resumen de incidencias al cierre de la jornada anterior.",
            CategoriaNotificacion.INCIDENCIAS, FECHA_AYER, "19:05", leida = true
        ),
        Notificacion(
            "N-001", "Tu sesión está activa",
            "Perfil de supervisor · Faena Los Aromos.",
            CategoriaNotificacion.SISTEMA, FECHA_AYER, "08:00", leida = true
        )
    )
}