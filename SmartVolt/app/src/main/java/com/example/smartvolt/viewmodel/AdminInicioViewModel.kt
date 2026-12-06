package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.EstadoCarga
import com.example.smartvolt.model.domain.ResumenInicioAdmin
import com.example.smartvolt.model.repository.AdminRepository
import com.example.smartvolt.model.repository.AdminRepositoryProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminInicioViewModel(
    private val repo: AdminRepository = AdminRepositoryProvider.repositorio
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoCarga<ResumenInicioAdmin>>(EstadoCarga.Cargando)
    val estado: StateFlow<EstadoCarga<ResumenInicioAdmin>> = _estado.asStateFlow()

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            _estado.value = EstadoCarga.Cargando
            _estado.value = ejecutarCarga { repo.obtenerResumenInicio() }
        }
    }
}
