package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.EstadoCarga
import com.example.smartvolt.model.domain.FormatoAdmin
import com.example.smartvolt.model.domain.ResumenRemuneraciones
import com.example.smartvolt.model.repository.AdminRepository
import com.example.smartvolt.model.repository.AdminRepositoryProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Remuneraciones: solo lectura para el administrador. */
class AdminRemuneracionesViewModel(
    private val repo: AdminRepository = AdminRepositoryProvider.repositorio
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoCarga<ResumenRemuneraciones>>(EstadoCarga.Cargando)
    val estado: StateFlow<EstadoCarga<ResumenRemuneraciones>> = _estado.asStateFlow()

    private var offsetPeriodo = 0

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            _estado.value = EstadoCarga.Cargando
            _estado.value = ejecutarCarga {
                repo.obtenerRemuneraciones(FormatoAdmin.periodoApi(offsetPeriodo))?.takeIf { it.detalle.isNotEmpty() }
            }
        }
    }

    fun cambiarPeriodo() {
        offsetPeriodo = (offsetPeriodo + 1) % 4
        cargar()
    }
}
