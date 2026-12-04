package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.Supervisor
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.model.repository.supervisor.ProveedorRepositorios
import com.example.smartvolt.model.repository.supervisor.SupervisorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PerfilSupervisorUiState(
    val cargando: Boolean = true,
    val supervisor: Supervisor? = null,
    val error: String? = null
)

class PerfilSupervisorViewModel(
    private val supervisorRepository: SupervisorRepository = ProveedorRepositorios.supervisor
) : ViewModel() {

    private val _estado = MutableStateFlow(PerfilSupervisorUiState())
    val estado: StateFlow<PerfilSupervisorUiState> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                val perfil = supervisorRepository.obtenerPerfil()
                _estado.update { it.copy(cargando = false, supervisor = perfil) }
            } catch (e: ErrorDeDatosException) {
                _estado.update {
                    it.copy(cargando = false, error = e.message ?: "No se pudo cargar el perfil")
                }
            }
        }
    }
}