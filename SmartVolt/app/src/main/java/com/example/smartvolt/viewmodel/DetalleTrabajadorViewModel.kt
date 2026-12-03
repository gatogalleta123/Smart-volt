package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.Faena
import com.example.smartvolt.model.domain.MarcaPersonal
import com.example.smartvolt.model.domain.ResumenJornada
import com.example.smartvolt.model.domain.TrabajadorFaena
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

data class DetalleTrabajadorUiState(
    val cargando: Boolean = true,
    val trabajador: TrabajadorFaena? = null,
    val faena: Faena? = null,
    val marcas: List<MarcaPersonal> = emptyList(),
    val jornada: ResumenJornada = ResumenJornada(),
    val fechaIso: String = "",
    val error: String? = null
)

class DetalleTrabajadorViewModel(
    private val trabajadorId: String,
    private val supervisorRepository: SupervisorRepository = ProveedorRepositorios.supervisor,
    private val personalRepository: PersonalRepository = ProveedorRepositorios.personal,
    private val fechaHoyIso: () -> String = ProveedorRepositorios.fechaHoyIso
) : ViewModel() {

    private val _estado = MutableStateFlow(DetalleTrabajadorUiState())
    val estado: StateFlow<DetalleTrabajadorUiState> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                val fecha = fechaHoyIso()
                coroutineScope {
                    val trabajador = async { personalRepository.obtenerTrabajador(trabajadorId) }
                    val marcas = async { personalRepository.obtenerMarcasDeTrabajador(trabajadorId) }
                    val perfil = async { supervisorRepository.obtenerPerfil() }

                    val encontrado = trabajador.await()
                    if (encontrado == null) {
                        _estado.update {
                            it.copy(cargando = false, error = "No se encontró al trabajador $trabajadorId")
                        }
                        return@coroutineScope
                    }
                    val listaMarcas = marcas.await()
                    _estado.update {
                        it.copy(
                            cargando = false,
                            trabajador = encontrado,
                            faena = perfil.await().faena.takeIf { f -> f.id == encontrado.faenaId },
                            marcas = listaMarcas,
                            jornada = ResumenJornada.de(listaMarcas, fecha),
                            fechaIso = fecha
                        )
                    }
                }
            } catch (e: ErrorDeDatosException) {
                _estado.update {
                    it.copy(cargando = false, error = e.message ?: "No se pudo cargar el trabajador")
                }
            }
        }
    }
}