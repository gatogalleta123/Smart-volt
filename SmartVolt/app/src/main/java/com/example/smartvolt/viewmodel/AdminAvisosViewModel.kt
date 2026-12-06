package com.example.smartvolt.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.*
import com.example.smartvolt.model.repository.AdminRepository
import com.example.smartvolt.model.repository.AdminRepositoryProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminAvisosViewModel(
    private val repo: AdminRepository = AdminRepositoryProvider.repositorio
) : AdminBaseViewModel() {

    private val _avisos = MutableStateFlow<EstadoCarga<List<AvisoAdmin>>>(EstadoCarga.Cargando)
    val avisos: StateFlow<EstadoCarga<List<AvisoAdmin>>> = _avisos.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _avisos.value = EstadoCarga.Cargando
            _avisos.value = ejecutarCarga { repo.obtenerAvisos() }
        }
    }

    // ---------- Formulario ----------
    private val _formulario = MutableStateFlow(FormularioAviso())
    val formulario: StateFlow<FormularioAviso> = _formulario.asStateFlow()

    private val _errores = MutableStateFlow(ErroresAviso())
    val errores: StateFlow<ErroresAviso> = _errores.asStateFlow()

    private val _destinatarios = MutableStateFlow<List<String>>(emptyList())
    val destinatarios: StateFlow<List<String>> = _destinatarios.asStateFlow()

    fun prepararFormulario() {
        _errores.value = ErroresAviso()
        viewModelScope.launch {
            val faenas = ejecutarCarga { repo.obtenerFaenas() }.datosOrNull().orEmpty().map { it.nombre }
            _destinatarios.value = faenas
            _formulario.value = FormularioAviso(destinatario = faenas.singleOrNull() ?: "")
        }
    }

    fun actualizarFormulario(nuevo: FormularioAviso) {
        _formulario.value = nuevo
        if (!_errores.value.esValido) _errores.value = ValidacionesAdmin.validarAviso(nuevo)
    }

    fun enviar(onExito: () -> Unit) {
        val errores = ValidacionesAdmin.validarAviso(_formulario.value)
        _errores.value = errores
        if (!errores.esValido) return
        ejecutarAccion(onExito) { repo.enviarAviso(_formulario.value) }
    }
}
