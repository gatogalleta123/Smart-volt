package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.FiltroAsistencia
import com.example.smartvolt.model.domain.ResumenAsistencia
import com.example.smartvolt.model.domain.Supervisor
import com.example.smartvolt.model.domain.TrabajadorFaena
import com.example.smartvolt.model.domain.filtrarAsistencia
import com.example.smartvolt.model.repository.supervisor.AsistenciaSupervisorRepository
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.model.repository.supervisor.PersonalRepository
import com.example.smartvolt.model.repository.supervisor.ProveedorRepositorios
import com.example.smartvolt.model.repository.supervisor.SupervisorRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AsistenciaSupervisorUiState(
    val cargando: Boolean = true,
    val supervisor: Supervisor? = null,
    val resumen: ResumenAsistencia? = null,
    val personal: List<TrabajadorFaena> = emptyList(),
    val fechaIso: String = "",
    val busqueda: String = "",
    val filtro: FiltroAsistencia = FiltroAsistencia.TODOS,
    val error: String? = null
) {
    /** Personal visible tras aplicar el filtro y la búsqueda. */
    val personalFiltrado: List<TrabajadorFaena>
        get() = personal.filtrarAsistencia(filtro, busqueda)
}

class AsistenciaSupervisorViewModel(
    private val supervisorRepository: SupervisorRepository = ProveedorRepositorios.supervisor,
    private val personalRepository: PersonalRepository = ProveedorRepositorios.personal,
    private val asistenciaRepository: AsistenciaSupervisorRepository = ProveedorRepositorios.asistencia,
    private val fechaHoyIso: () -> String = ProveedorRepositorios.fechaHoyIso
) : ViewModel() {

    private val _estado = MutableStateFlow(AsistenciaSupervisorUiState())
    val estado: StateFlow<AsistenciaSupervisorUiState> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                val fecha = fechaHoyIso()
                coroutineScope {
                    val perfil = async { supervisorRepository.obtenerPerfil() }
                    val resumen = async { asistenciaRepository.obtenerResumenDelDia(fecha) }
                    val personal = async { personalRepository.obtenerPersonal() }
                    _estado.update {
                        it.copy(
                            cargando = false,
                            supervisor = perfil.await(),
                            resumen = resumen.await(),
                            personal = personal.await(),
                            fechaIso = fecha
                        )
                    }
                }
            } catch (e: ErrorDeDatosException) {
                _estado.update {
                    it.copy(cargando = false, error = e.message ?: "No se pudo cargar la asistencia")
                }
            }
        }
    }

    fun cambiarBusqueda(texto: String) = _estado.update { it.copy(busqueda = texto) }

    fun cambiarFiltro(filtro: FiltroAsistencia) = _estado.update { it.copy(filtro = filtro) }
}