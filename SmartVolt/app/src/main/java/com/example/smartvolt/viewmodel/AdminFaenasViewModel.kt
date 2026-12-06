package com.example.smartvolt.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.*
import com.example.smartvolt.model.repository.AdminRepository
import com.example.smartvolt.model.repository.AdminRepositoryProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminFaenasViewModel(
    private val repo: AdminRepository = AdminRepositoryProvider.repositorio
) : AdminBaseViewModel() {

    private val _faenas = MutableStateFlow<EstadoCarga<List<FaenaAdmin>>>(EstadoCarga.Cargando)
    val faenas: StateFlow<EstadoCarga<List<FaenaAdmin>>> = _faenas.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _faenas.value = EstadoCarga.Cargando
            _faenas.value = ejecutarCarga { repo.obtenerFaenas() }
        }
    }

    /** Si la faena tiene trabajadores, el repositorio lanza ReglaNegocioException y se muestra el diálogo. */
    fun desactivar(id: String, onExito: () -> Unit = { cargar() }) =
        ejecutarAccion(onExito) { repo.desactivarFaena(id) }

    // ---------- Formulario (nueva / editar) ----------
    private val _formulario = MutableStateFlow(FormularioFaena())
    val formulario: StateFlow<FormularioFaena> = _formulario.asStateFlow()

    private val _errores = MutableStateFlow(ErroresFaena())
    val errores: StateFlow<ErroresFaena> = _errores.asStateFlow()

    private val _supervisores = MutableStateFlow<List<String>>(emptyList())
    val supervisores: StateFlow<List<String>> = _supervisores.asStateFlow()

    private val _estadoFormulario = MutableStateFlow<EstadoCarga<String>>(EstadoCarga.Cargando)
    val estadoFormulario: StateFlow<EstadoCarga<String>> = _estadoFormulario.asStateFlow()

    private var idEdicion: String? = null

    fun prepararFormulario(id: String?) {
        idEdicion = id
        _errores.value = ErroresFaena()
        viewModelScope.launch {
            _estadoFormulario.value = EstadoCarga.Cargando
            _estadoFormulario.value = ejecutarCarga {
                _supervisores.value = repo.obtenerSupervisores()
                if (id == null) {
                    _formulario.value = FormularioFaena()
                    ""
                } else {
                    repo.obtenerFaena(id)?.also { _formulario.value = it.aFormulario() }?.nombre
                }
            }
        }
    }

    fun actualizarFormulario(nuevo: FormularioFaena) {
        _formulario.value = nuevo
        if (!_errores.value.esValido) _errores.value = ValidacionesAdmin.validarFaena(nuevo)
    }

    fun guardar(onExito: () -> Unit) {
        val errores = ValidacionesAdmin.validarFaena(_formulario.value)
        _errores.value = errores
        if (!errores.esValido) return
        ejecutarAccion(onExito) { repo.guardarFaena(idEdicion, _formulario.value) }
    }

    fun desactivarEnEdicion(onExito: () -> Unit) {
        val id = idEdicion ?: return
        desactivar(id, onExito)
    }
}
