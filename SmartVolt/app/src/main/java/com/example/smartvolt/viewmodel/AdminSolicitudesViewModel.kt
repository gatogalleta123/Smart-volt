package com.example.smartvolt.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.*
import com.example.smartvolt.model.repository.AdminRepository
import com.example.smartvolt.model.repository.AdminRepositoryProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Se crea una sola vez en MainAdminContainerView: alimenta también el contador de la barra inferior. */
class AdminSolicitudesViewModel(
    private val repo: AdminRepository = AdminRepositoryProvider.repositorio
) : AdminBaseViewModel() {

    private val _estado = MutableStateFlow<EstadoCarga<List<SolicitudCorreccion>>>(EstadoCarga.Cargando)
    val estado: StateFlow<EstadoCarga<List<SolicitudCorreccion>>> = _estado.asStateFlow()

    private val _filtro = MutableStateFlow(FiltroSolicitud.PENDIENTES)
    val filtro: StateFlow<FiltroSolicitud> = _filtro.asStateFlow()

    val pendientes: StateFlow<Int> = _estado
        .map { e -> e.datosOrNull().orEmpty().count { it.estado == EstadoSolicitud.PENDIENTE } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val visibles: StateFlow<List<SolicitudCorreccion>> = combine(_estado, _filtro) { estado, filtro ->
        estado.datosOrNull().orEmpty().filter { filtro.estado == null || it.estado == filtro.estado }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init { cargar() }

    fun cambiarFiltro(f: FiltroSolicitud) { _filtro.value = f }

    fun cargar(silencioso: Boolean = false) {
        viewModelScope.launch {
            if (!silencioso) _estado.value = EstadoCarga.Cargando
            _estado.value = ejecutarCarga { repo.obtenerSolicitudes() }
        }
    }

    fun aprobar(id: String) = ejecutarAccion(onExito = { cargar(silencioso = true) }) {
        repo.aprobarSolicitud(id)
    }

    fun rechazar(id: String, motivo: String) {
        // La validación vive en ValidacionesAdmin; aquí se protege la regla de negocio.
        if (ValidacionesAdmin.validarMotivoRechazo(motivo) != null) return
        ejecutarAccion(onExito = { cargar(silencioso = true) }) { repo.rechazarSolicitud(id, motivo) }
    }
}
