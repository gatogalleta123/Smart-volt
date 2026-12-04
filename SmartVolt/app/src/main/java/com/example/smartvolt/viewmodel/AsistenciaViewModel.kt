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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import com.example.smartvolt.model.local.preferences.PreferenciasSesion
import kotlinx.coroutines.flow.first

data class EstadoSincronizacion(
    val mensaje: String,
    val esError: Boolean
)

class AsistenciaViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencias = PreferenciasSesion(application)

    private val repository = MarcaRepository(
        dao = SmartVoltDatabase.getInstance(application).marcaDao(),
        obtenerTrabajadorId = { preferencias.sesion.first()?.trabajadorId }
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

    fun sincronizar() {
        if (_sincronizando.value) return

        viewModelScope.launch {
            _sincronizando.value = true
            _estadoSincronizacion.value = null
            try {
                val enviadas = repository.sincronizarPendientes()
                val mensaje = when (enviadas) {
                    0 -> "No hay marcas pendientes para sincronizar."
                    1 -> "Se sincronizó 1 marca."
                    else -> "Se sincronizaron $enviadas marcas."
                }
                _estadoSincronizacion.value = EstadoSincronizacion(mensaje, esError = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                Log.e("AsistenciaViewModel", "No se pudo conectar con el servidor de asistencia", e)
                _estadoSincronizacion.value = EstadoSincronizacion(
                    "No se pudo conectar con el servidor. Verifica la IP configurada, que el backend esté activo y que el teléfono pueda acceder a esa red.",
                    esError = true
                )
            } catch (e: HttpException) {
                Log.e("AsistenciaViewModel", "El servidor rechazó la sincronización de asistencia", e)
                _estadoSincronizacion.value = EstadoSincronizacion(
                    "El servidor rechazó la sincronización (HTTP ${e.code()}). Revisa los datos de la marca y los registros del backend.",
                    esError = true
                )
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