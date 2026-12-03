package com.example.smartvolt.model.repository.supervisor

import com.example.smartvolt.model.domain.EstadoDiaAsistencia
import com.example.smartvolt.model.domain.Incidencia
import com.example.smartvolt.model.domain.MarcaPersonal
import com.example.smartvolt.model.domain.Notificacion
import com.example.smartvolt.model.domain.ResumenAsistencia
import com.example.smartvolt.model.domain.ResumenPeriodo
import com.example.smartvolt.model.domain.Supervisor
import com.example.smartvolt.model.domain.TrabajadorFaena
import kotlinx.coroutines.flow.Flow

/**
 * Contratos de datos del supervisor. Las pantallas y ViewModels solo dependen de estas
 * interfaces. Todas pueden lanzar [ErrorDeDatosException].
 */
interface SupervisorRepository {
    suspend fun obtenerPerfil(): Supervisor
}

interface PersonalRepository {
    suspend fun obtenerPersonal(): List<TrabajadorFaena>
    suspend fun obtenerTrabajador(id: String): TrabajadorFaena?
    suspend fun obtenerMarcasDeTrabajador(id: String): List<MarcaPersonal>
}

interface AsistenciaSupervisorRepository {
    suspend fun obtenerResumenDelDia(fechaIso: String): ResumenAsistencia
    suspend fun guardarRegistroDelDia(fechaIso: String)
    suspend fun obtenerResumenPeriodo(desdeIso: String, hastaIso: String): ResumenPeriodo
    /** Estado de cada día del mes (clave = día 1..31). Los días sin dato no aparecen. */
    suspend fun obtenerEstadosCalendario(anio: Int, mes: Int): Map<Int, EstadoDiaAsistencia>
    suspend fun obtenerMarcasDelDia(fechaIso: String): List<MarcaPersonal>
}

interface IncidenciaRepository {
    suspend fun obtenerPendientes(): List<Incidencia>
    suspend fun obtenerPorId(id: String): Incidencia?
}

interface NotificacionRepository {
    fun observarNotificaciones(): Flow<List<Notificacion>>
    suspend fun marcarComoLeida(id: String)
    suspend fun marcarTodasComoLeidas()
}