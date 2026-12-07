package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.DatosTrabajador
import com.example.smartvolt.model.domain.DiaSemana
import com.example.smartvolt.model.remote.RetrofitClient
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PerfilTrabajadorViewModel : ViewModel() {

    private val _datos = MutableStateFlow(DatosTrabajador())
    val datos: StateFlow<DatosTrabajador> = _datos.asStateFlow()

    init {
        cargarDatos()
    }


    private fun cargarDatos() = viewModelScope.launch {
        // El perfil autenticado evita mostrar información de demostración como si fuera real.
        val respuesta = runCatching { RetrofitClient.perfilApi.obtenerPropio() }.getOrNull()
            ?: return@launch
        val perfil = respuesta.body()?.takeIf { respuesta.isSuccessful } ?: return@launch
        _datos.value = DatosTrabajador(
            rut = perfil.rut,
            nombreCompleto = perfil.nombreCompleto,
            cargo = perfil.cargo,
            areaTrabajo = perfil.areaTrabajo.orEmpty(),
            tipoContrato = perfil.tipoContrato.orEmpty(),
            horasSemanales = perfil.horasSemanales ?: 0,
            diasJornada = setOf(DiaSemana.LUNES, DiaSemana.MARTES, DiaSemana.MIERCOLES,
                DiaSemana.JUEVES, DiaSemana.VIERNES),
            // El backend aún no administra fecha de ingreso; no se inventa una fecha.
            fechaIngreso = "",
            sueldoBruto = perfil.sueldoBruto?.toLong() ?: 0L,
            sueldoLiquido = perfil.sueldoLiquido?.toLong() ?: 0L
        )
    }
}
