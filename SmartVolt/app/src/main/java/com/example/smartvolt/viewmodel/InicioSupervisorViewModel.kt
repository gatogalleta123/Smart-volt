package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.ResumenAsistencia
import com.example.smartvolt.model.domain.Supervisor
import com.example.smartvolt.model.domain.TrabajadorFaena
import com.example.smartvolt.model.repository.supervisor.AsistenciaSupervisorRepository
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.model.repository.supervisor.PersonalRepository
import com.example.smartvolt.model.repository.supervisor.ProveedorRepositorios
import com.example.smartvolt.model.repository.supervisor.SupervisorRepository
import com.example.smartvolt.util.hoyIso
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InicioSupervisorUiState(
    val cargando: Boolean = true,
    val supervisor: Supervisor? = null,
    val resumen: ResumenAsistencia? = null,
    val personalConEntrada: List<TrabajadorFaena> = emptyList(),
    val error: String? = null,
    val guardando: Boolean = false,
    val registroGuardado: Boolean = false,
    val errorAlGuardar: String? = null
)

class InicioSupervisorViewModel(
    private val supervisorRepository: SupervisorRepository = ProveedorRepositorios.supervisor,
    private val personalRepository: PersonalRepository = ProveedorRepositorios.personal,
    private val asistenciaRepository: AsistenciaSupervisorRepository = ProveedorRepositorios.asistencia,
    private val fechaHoyIso: () -> String = ::hoyIso
) : ViewModel() {

    private val _estado = MutableStateFlow(InicioSupervisorUiState())
    val estado: StateFlow<InicioSupervisorUiState> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                val fecha = fechaHoyIso()
                val (supervisor, resumen, personal) = coroutineScope {
                    val perfil = async { supervisorRepository.obtenerPerfil() }
                    val resumenDia = async { asistenciaRepository.obtenerResumenDelDia(fecha) }
                    val listado = async { personalRepository.obtenerPersonal() }
                    Triple(perfil.await(), resumenDia.await(), listado.await())
                }
                _estado.update {
                    it.copy(
                        cargando = false,
                        supervisor = supervisor,
                        resumen = resumen,
                        personalConEntrada = personal.filter { t -> t.horaEntrada != null }
                    )
                }
            } catch (e: ErrorDeDatosException) {
                _estado.update {
                    it.copy(cargando = false, error = e.message ?: "No se pudieron cargar los datos")
                }
            }
        }
    }

    fun guardarRegistro() {
        if (_estado.value.guardando) return
        _estado.update { it.copy(guardando = true) }
        viewModelScope.launch {
            try {
                asistenciaRepository.guardarRegistroDelDia(fechaHoyIso())
                _estado.update { it.copy(guardando = false, registroGuardado = true) }
            } catch (e: ErrorDeDatosException) {
                _estado.update {
                    it.copy(guardando = false, errorAlGuardar = e.message ?: "No se pudo guardar el registro")
                }
            }
        }
    }

    fun cerrarAvisoGuardado() = _estado.update { it.copy(registroGuardado = false) }

    fun cerrarErrorAlGuardar() = _estado.update { it.copy(errorAlGuardar = null) }
}