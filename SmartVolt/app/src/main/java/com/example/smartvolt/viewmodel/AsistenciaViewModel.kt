package com.example.smartvolt.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.RegistroMarca
import com.example.smartvolt.model.domain.TipoMarca
import com.example.smartvolt.model.local.database.SmartVoltDatabase
import com.example.smartvolt.model.repository.MarcaRepository
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.smartvolt.model.repository.ResultadoSincronizacion
import java.time.LocalDate
import java.time.ZoneId
import com.example.smartvolt.model.remote.SesionAutenticada

data class EstadoSincronizacion(
    val mensaje: String,
    val esError: Boolean
)

class AsistenciaViewModel(application: Application) : AndroidViewModel(application) {


    private val repository = MarcaRepository(
        dao = SmartVoltDatabase.getInstance(application).marcaDao(),
        haySesion = { SesionAutenticada.actual != null }
    )

    /** Marcas del mes guardadas en Room (las mismas que crea la pantalla Marcaje). */
    val marcasDelMes: StateFlow<List<RegistroMarca>> = repository.observarMarcasDelMes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /** Todas las marcas, en orden de más reciente a más antigua. */
    val marcasGuardadas: StateFlow<List<RegistroMarca>> = repository.observarMarcas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /** Días distintos del mes con marca de entrada = asistencias. */
    val asistenciasDelMes: StateFlow<Int> = marcasDelMes
        .map { lista ->
            lista.filter { it.tipo == TipoMarca.ENTRADA }
                .map { it.fecha }
                .distinct()
                .size
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    private val _sincronizando = MutableStateFlow(false)
    val sincronizando: StateFlow<Boolean> = _sincronizando.asStateFlow()

    private val _estadoSincronizacion = MutableStateFlow<EstadoSincronizacion?>(null)
    val estadoSincronizacion: StateFlow<EstadoSincronizacion?> = _estadoSincronizacion.asStateFlow()

    init {
        sincronizar()
    }

    fun sincronizar() {
        if (_sincronizando.value) return

        _sincronizando.value = true
        viewModelScope.launch {
            _estadoSincronizacion.value = null
            try {
                _estadoSincronizacion.value = repository.sincronizarPendientes().aEstado()
                val ahora = LocalDate.now(ZoneId.of("America/Santiago"))
                repository.actualizarDesdeBackend(ahora.year, ahora.monthValue)
            } catch (e: IOException) {
                _estadoSincronizacion.value = EstadoSincronizacion(
                    "No se pudo actualizar el historial desde el servidor. Se muestran las marcas guardadas en el dispositivo.",
                    esError = true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: JsonParseException) {
                Log.e("AsistenciaViewModel", "Respuesta inválida del servidor de asistencia", e)
                _estadoSincronizacion.value = EstadoSincronizacion(
                    "El servidor respondió, pero la respuesta no se pudo interpretar.",
                    esError = true
                )
            } finally {
                _sincronizando.value = false
            }
        }
    }
}

/** Traduce el resultado del repositorio al mensaje que ve el usuario. */
internal fun ResultadoSincronizacion.aEstado(): EstadoSincronizacion = when {
    sinSesion -> EstadoSincronizacion("Tu sesión expiró. Inicia sesión de nuevo para sincronizar.", true)
    sinConexion -> EstadoSincronizacion(
        "No se pudo conectar con el servidor. Las marcas siguen guardadas y se reintentarán después.", true
    )
    respuestaInesperada -> EstadoSincronizacion(
        "El servidor aceptó la conexión, pero devolvió una respuesta incompleta. Las marcas siguen pendientes.", true
    )
    rechazadas > 0 -> EstadoSincronizacion(
        "El servidor rechazó $rechazadas marca(s) (HTTP $codigoHttp). Se enviaron $enviadas.", true
    )
    enviadas == 0 -> EstadoSincronizacion("No hay marcas pendientes para sincronizar.", false)
    enviadas == 1 -> EstadoSincronizacion("Se sincronizó 1 marca.", false)
    else -> EstadoSincronizacion("Se sincronizaron $enviadas marcas.", false)
}