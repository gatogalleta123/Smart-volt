package com.example.smartvolt.model.repository.supervisor.mock

import com.example.smartvolt.model.domain.EstadoDiaAsistencia
import com.example.smartvolt.model.domain.EstadoPresencia
import com.example.smartvolt.model.domain.MarcaPersonal
import com.example.smartvolt.model.domain.ResumenAsistencia
import com.example.smartvolt.model.domain.ResumenPeriodo
import com.example.smartvolt.model.repository.supervisor.AsistenciaSupervisorRepository
import kotlinx.coroutines.delay
import java.util.Calendar

class MockAsistenciaSupervisorRepository : AsistenciaSupervisorRepository {

    // "Hoy" del mock: diciembre 2026 (mes 0-11 -> 11)
    private companion object {
        const val ANIO_HOY = 2026
        const val MES_HOY = 11
        const val DIA_HOY = 3
    }

    override suspend fun obtenerResumenDelDia(fechaIso: String): ResumenAsistencia {
        delay(DatosMockSupervisor.LATENCIA_MS)
        val personal = DatosMockSupervisor.personal
        return ResumenAsistencia(
            asignados = personal.size,
            presentes = personal.count { it.presencia == EstadoPresencia.PRESENTE },
            faltantes = personal.count { it.presencia == EstadoPresencia.FALTANTE },
            porRevisar = personal.count { it.requiereRevision }
        )
    }

    override suspend fun guardarRegistroDelDia(fechaIso: String) {
        delay(DatosMockSupervisor.LATENCIA_MS)
    }

    /** Mock: devuelve el período de ejemplo (15 trabajadores x 3 días = 45 jornadas). */
    override suspend fun obtenerResumenPeriodo(desdeIso: String, hastaIso: String): ResumenPeriodo {
        delay(DatosMockSupervisor.LATENCIA_MS)
        return ResumenPeriodo(desdeIso, hastaIso, asistidos = 42, ausentes = 3)
    }

    override suspend fun obtenerEstadosCalendario(anio: Int, mes: Int): Map<Int, EstadoDiaAsistencia> {
        delay(DatosMockSupervisor.LATENCIA_MS)
        val claveMes = anio * 100 + mes
        val claveHoy = ANIO_HOY * 100 + MES_HOY
        return when {
            claveMes == claveHoy -> mapOf(
                1 to EstadoDiaAsistencia.ASISTIDO,
                2 to EstadoDiaAsistencia.ASISTIDO,
                DIA_HOY to EstadoDiaAsistencia.HOY
            )
            claveMes > claveHoy -> emptyMap()
            else -> estadosDeMesPasado(anio, mes)
        }
    }

    /** Meses anteriores: fines de semana no laborales, el resto asistido (día 8 ausente). */
    private fun estadosDeMesPasado(anio: Int, mes: Int): Map<Int, EstadoDiaAsistencia> {
        val primero = Calendar.getInstance().apply { clear(); set(anio, mes, 1) }
        val diasDelMes = primero.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (1..diasDelMes).associateWith { dia ->
            val diaSemana = Calendar.getInstance().apply { clear(); set(anio, mes, dia) }
                .get(Calendar.DAY_OF_WEEK)
            when {
                diaSemana == Calendar.SATURDAY || diaSemana == Calendar.SUNDAY ->
                    EstadoDiaAsistencia.NO_LABORAL
                dia == 8 -> EstadoDiaAsistencia.AUSENTE
                else -> EstadoDiaAsistencia.ASISTIDO
            }
        }
    }

    override suspend fun obtenerMarcasDelDia(fechaIso: String): List<MarcaPersonal> {
        delay(DatosMockSupervisor.LATENCIA_MS)
        return DatosMockSupervisor.marcasHistoricas.filter { it.fechaIso == fechaIso }
    }
}