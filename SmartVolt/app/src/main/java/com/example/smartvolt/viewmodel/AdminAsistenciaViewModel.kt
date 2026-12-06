package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.*
import com.example.smartvolt.model.repository.AdminRepository
import com.example.smartvolt.model.repository.AdminRepositoryProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Asistencia del día + pantallas hijas (detalle, historial, ubicación) + horas extra.
 * Cada pantalla llama a su propio "cargar..." (la instancia es una por destino de navegación).
 */
class AdminAsistenciaViewModel(
    private val repo: AdminRepository = AdminRepositoryProvider.repositorio
) : ViewModel() {

    // ---------- Lista del día ----------
    private val _asistencia = MutableStateFlow<EstadoCarga<AsistenciaDia>>(EstadoCarga.Cargando)
    val asistencia: StateFlow<EstadoCarga<AsistenciaDia>> = _asistencia.asStateFlow()

    private val _filtro = MutableStateFlow(FiltroAsistenciaAdmin.TODOS)
    val filtro: StateFlow<FiltroAsistenciaAdmin> = _filtro.asStateFlow()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    val trabajadoresVisibles: StateFlow<List<TrabajadorAsistencia>> =
        combine(_asistencia, _filtro, _busqueda) { estado, filtro, texto ->
            estado.datosOrNull()?.trabajadores.orEmpty()
                .filter { filtro.acepta(it) && it.nombre.contains(texto.trim(), ignoreCase = true) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun cambiarFiltro(f: FiltroAsistenciaAdmin) { _filtro.value = f }
    fun cambiarBusqueda(t: String) { _busqueda.value = t }

    fun cargarAsistencia() {
        viewModelScope.launch {
            _asistencia.value = EstadoCarga.Cargando
            _asistencia.value = ejecutarCarga { repo.obtenerAsistenciaHoy()?.takeIf { it.trabajadores.isNotEmpty() } }
        }
    }

    // ---------- Detalle del trabajador ----------
    private val _detalle = MutableStateFlow<EstadoCarga<DetalleTrabajador>>(EstadoCarga.Cargando)
    val detalle: StateFlow<EstadoCarga<DetalleTrabajador>> = _detalle.asStateFlow()

    fun cargarDetalle(id: String) {
        viewModelScope.launch {
            _detalle.value = EstadoCarga.Cargando
            _detalle.value = ejecutarCarga { repo.obtenerDetalleTrabajador(id)?.takeIf { it.marcas.isNotEmpty() } }
        }
    }

    // ---------- Historial de marcas (auditoría) ----------
    private val _historial = MutableStateFlow<EstadoCarga<HistorialMarcas>>(EstadoCarga.Cargando)
    val historial: StateFlow<EstadoCarga<HistorialMarcas>> = _historial.asStateFlow()

    fun cargarHistorial(id: String) {
        viewModelScope.launch {
            _historial.value = EstadoCarga.Cargando
            _historial.value = ejecutarCarga { repo.obtenerHistorialMarcas(id)?.takeIf { it.marcas.isNotEmpty() } }
        }
    }

    // ---------- Ubicación de la marca ----------
    private val _ubicacion = MutableStateFlow<EstadoCarga<UbicacionMarca>>(EstadoCarga.Cargando)
    val ubicacion: StateFlow<EstadoCarga<UbicacionMarca>> = _ubicacion.asStateFlow()

    fun cargarUbicacion(idMarca: String) {
        viewModelScope.launch {
            _ubicacion.value = EstadoCarga.Cargando
            _ubicacion.value = ejecutarCarga { repo.obtenerUbicacionMarca(idMarca) }
        }
    }

    // ---------- Horas extra ----------
    private val _horasExtra = MutableStateFlow<EstadoCarga<ResumenHorasExtra>>(EstadoCarga.Cargando)
    val horasExtra: StateFlow<EstadoCarga<ResumenHorasExtra>> = _horasExtra.asStateFlow()

    private var offsetPeriodo = 0

    fun cargarHorasExtra() {
        viewModelScope.launch {
            _horasExtra.value = EstadoCarga.Cargando
            _horasExtra.value = ejecutarCarga {
                repo.obtenerHorasExtra(FormatoAdmin.periodoApi(offsetPeriodo))?.takeIf { it.jornadas.isNotEmpty() }
            }
        }
    }

    /** Recorre los últimos 4 meses (0 = actual). */
    fun cambiarPeriodo() {
        offsetPeriodo = (offsetPeriodo + 1) % 4
        cargarHorasExtra()
    }
}
