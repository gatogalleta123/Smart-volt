package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.PuntoMapa
import com.example.smartvolt.model.domain.ResumenAsistencia
import com.example.smartvolt.model.domain.Supervisor
import com.example.smartvolt.model.domain.TrabajadorFaena
import com.example.smartvolt.model.domain.puntosDelDia
import com.example.smartvolt.model.repository.supervisor.AsistenciaSupervisorRepository
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.model.repository.supervisor.PersonalRepository
import com.example.smartvolt.model.repository.supervisor.ProveedorRepositorios
import com.example.smartvolt.model.repository.supervisor.SupervisorRepository
import com.example.smartvolt.ui.util.horaActualTexto
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class VistaPersonal(val etiqueta: String) {
    LISTA("Lista"),
    MAPA("Mapa")
}

data class PersonalUiState(
    val cargando: Boolean = true,
    val supervisor: Supervisor? = null,
    val resumen: ResumenAsistencia? = null,
    val personal: List<TrabajadorFaena> = emptyList(),
    val puntosMapa: List<PuntoMapa> = emptyList(),
    val fechaIso: String = "",
    val horaConsulta: String = "",
    val vista: VistaPersonal = VistaPersonal.LISTA,
    val error: String? = null
) {
    /** Asignados que no aparecen en el mapa porque hoy no tienen marca con coordenadas. */
    val sinUbicacion: Int get() = (personal.size - puntosMapa.size).coerceAtLeast(0)
}

class PersonalViewModel(
    private val supervisorRepository: SupervisorRepository = ProveedorRepositorios.supervisor,
    private val personalRepository: PersonalRepository = ProveedorRepositorios.personal,
    private val asistenciaRepository: AsistenciaSupervisorRepository = ProveedorRepositorios.asistencia,
    private val fechaHoyIso: () -> String = ProveedorRepositorios.fechaHoyIso,
    private val horaActual: () -> String = ::horaActualTexto
) : ViewModel() {

    private val _estado = MutableStateFlow(PersonalUiState())
    val estado: StateFlow<PersonalUiState> = _estado.asStateFlow()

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
                    val marcas = async { asistenciaRepository.obtenerMarcasDelDia(fecha) }

                    val supervisor = perfil.await()
                    _estado.update {
                        it.copy(
                            cargando = false,
                            supervisor = supervisor,
                            resumen = resumen.await(),
                            personal = personal.await(),
                            puntosMapa = puntosDelDia(marcas.await(), supervisor.faena.perimetro),
                            fechaIso = fecha,
                            horaConsulta = horaActual()
                        )
                    }
                }
            } catch (e: ErrorDeDatosException) {
                _estado.update {
                    it.copy(cargando = false, error = e.message ?: "No se pudo cargar el personal")
                }
            }
        }
    }

    fun cambiarVista(vista: VistaPersonal) = _estado.update { it.copy(vista = vista) }
}