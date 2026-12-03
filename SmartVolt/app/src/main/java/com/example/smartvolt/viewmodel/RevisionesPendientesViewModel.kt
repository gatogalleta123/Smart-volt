package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.FiltroIncidencia
import com.example.smartvolt.model.domain.Incidencia
import com.example.smartvolt.model.domain.filtrarIncidencias
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.model.repository.supervisor.IncidenciaRepository
import com.example.smartvolt.model.repository.supervisor.ProveedorRepositorios
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RevisionesUiState(
    val cargando: Boolean = true,
    val incidencias: List<Incidencia> = emptyList(),
    val filtro: FiltroIncidencia = FiltroIncidencia.TODAS,
    val seleccionada: Incidencia? = null,
    val error: String? = null
) {
    val filtradas: List<Incidencia> get() = incidencias.filtrarIncidencias(filtro)
}

class RevisionesPendientesViewModel(
    private val incidenciaRepository: IncidenciaRepository = ProveedorRepositorios.incidencias
) : ViewModel() {

    private val _estado = MutableStateFlow(RevisionesUiState())
    val estado: StateFlow<RevisionesUiState> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                val pendientes = incidenciaRepository.obtenerPendientes()
                _estado.update { it.copy(cargando = false, incidencias = pendientes) }
            } catch (e: ErrorDeDatosException) {
                _estado.update {
                    it.copy(cargando = false, error = e.message ?: "No se pudieron cargar las revisiones")
                }
            }
        }
    }

    fun cambiarFiltro(filtro: FiltroIncidencia) = _estado.update { it.copy(filtro = filtro) }

    fun seleccionar(incidencia: Incidencia) = _estado.update { it.copy(seleccionada = incidencia) }

    fun cerrarDetalle() = _estado.update { it.copy(seleccionada = null) }
}