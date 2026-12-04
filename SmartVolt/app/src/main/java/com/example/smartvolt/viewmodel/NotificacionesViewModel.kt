package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.FiltroNotificacion
import com.example.smartvolt.model.domain.Notificacion
import com.example.smartvolt.model.domain.Supervisor
import com.example.smartvolt.model.domain.agruparPorFecha
import com.example.smartvolt.model.domain.contarSinLeer
import com.example.smartvolt.model.domain.filtrarNotificaciones
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.model.repository.supervisor.NotificacionRepository
import com.example.smartvolt.model.repository.supervisor.ProveedorRepositorios
import com.example.smartvolt.model.repository.supervisor.SupervisorRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotificacionesUiState(
    val cargando: Boolean = true,
    val supervisor: Supervisor? = null,
    val notificaciones: List<Notificacion> = emptyList(),
    val filtro: FiltroNotificacion = FiltroNotificacion.TODAS,
    val hoyIso: String = "",
    val error: String? = null,
    val errorAccion: String? = null
) {
    val sinLeer: Int get() = notificaciones.contarSinLeer()

    /** Notificaciones visibles tras el filtro, agrupadas por día. */
    val grupos: List<Pair<String, List<Notificacion>>>
        get() = notificaciones.filtrarNotificaciones(filtro).agruparPorFecha()
}

class NotificacionesViewModel(
    private val supervisorRepository: SupervisorRepository = ProveedorRepositorios.supervisor,
    private val notificacionRepository: NotificacionRepository = ProveedorRepositorios.notificaciones,
    private val fechaHoyIso: () -> String = ProveedorRepositorios.fechaHoyIso
) : ViewModel() {

    private val _estado = MutableStateFlow(NotificacionesUiState())
    val estado: StateFlow<NotificacionesUiState> = _estado.asStateFlow()

    private var jobObservacion: Job? = null

    init {
        cargar()
    }

    fun cargar() {
        jobObservacion?.cancel()
        _estado.update { it.copy(cargando = true, error = null, hoyIso = fechaHoyIso()) }
        jobObservacion = viewModelScope.launch {
            try {
                val perfil = supervisorRepository.obtenerPerfil()
                _estado.update { it.copy(supervisor = perfil) }
                // El flujo se mantiene abierto: cualquier cambio de lectura se refleja solo
                notificacionRepository.observarNotificaciones().collect { lista ->
                    _estado.update { it.copy(cargando = false, notificaciones = lista) }
                }
            } catch (e: ErrorDeDatosException) {
                _estado.update {
                    it.copy(cargando = false, error = e.message ?: "No se pudieron cargar los avisos")
                }
            }
        }
    }

    fun cambiarFiltro(filtro: FiltroNotificacion) = _estado.update { it.copy(filtro = filtro) }

    fun marcarComoLeida(notificacion: Notificacion) {
        if (notificacion.leida) return
        ejecutarAccion { notificacionRepository.marcarComoLeida(notificacion.id) }
    }

    fun marcarTodasComoLeidas() {
        if (_estado.value.sinLeer == 0) return
        ejecutarAccion { notificacionRepository.marcarTodasComoLeidas() }
    }

    private fun ejecutarAccion(accion: suspend () -> Unit) {
        _estado.update { it.copy(errorAccion = null) }
        viewModelScope.launch {
            try {
                accion()
            } catch (e: ErrorDeDatosException) {
                _estado.update {
                    it.copy(errorAccion = e.message ?: "No se pudo actualizar la notificación")
                }
            }
        }
    }
}