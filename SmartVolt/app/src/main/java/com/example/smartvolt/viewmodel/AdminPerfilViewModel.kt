package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.DatosAdmin
import com.example.smartvolt.model.domain.EstadoCarga
import com.example.smartvolt.model.repository.AdminRepository
import com.example.smartvolt.model.repository.AdminRepositoryProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminPerfilViewModel(
    private val repo: AdminRepository = AdminRepositoryProvider.repositorio
) : ViewModel() {

    private val _perfil = MutableStateFlow<EstadoCarga<DatosAdmin>>(EstadoCarga.Cargando)
    val perfil: StateFlow<EstadoCarga<DatosAdmin>> = _perfil.asStateFlow()

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            _perfil.value = EstadoCarga.Cargando
            _perfil.value = ejecutarCarga { repo.obtenerPerfil() }
        }
    }
}
