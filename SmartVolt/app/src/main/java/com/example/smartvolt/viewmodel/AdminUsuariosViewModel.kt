package com.example.smartvolt.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.*
import com.example.smartvolt.model.repository.AdminRepository
import com.example.smartvolt.model.repository.AdminRepositoryProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminUsuariosViewModel(
    private val repo: AdminRepository = AdminRepositoryProvider.repositorio
) : AdminBaseViewModel() {

    // ---------- Lista ----------
    private val _usuarios = MutableStateFlow<EstadoCarga<List<UsuarioAdmin>>>(EstadoCarga.Cargando)
    val usuarios: StateFlow<EstadoCarga<List<UsuarioAdmin>>> = _usuarios.asStateFlow()

    private val _filtro = MutableStateFlow(FiltroUsuario.TODOS)
    val filtro: StateFlow<FiltroUsuario> = _filtro.asStateFlow()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    val visibles: StateFlow<List<UsuarioAdmin>> = combine(_usuarios, _filtro, _busqueda) { e, f, t ->
        e.datosOrNull().orEmpty().filter { f.acepta(it) && it.nombre.contains(t.trim(), ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun cambiarFiltro(f: FiltroUsuario) { _filtro.value = f }
    fun cambiarBusqueda(t: String) { _busqueda.value = t }

    fun cargar() {
        viewModelScope.launch {
            _usuarios.value = EstadoCarga.Cargando
            _usuarios.value = ejecutarCarga { repo.obtenerUsuarios() }
        }
    }

    // ---------- Formulario (crear / editar) ----------
    private val _formulario = MutableStateFlow(FormularioUsuario())
    val formulario: StateFlow<FormularioUsuario> = _formulario.asStateFlow()

    private val _errores = MutableStateFlow(ErroresUsuario())
    val errores: StateFlow<ErroresUsuario> = _errores.asStateFlow()

    private val _faenas = MutableStateFlow<List<String>>(emptyList())
    val faenas: StateFlow<List<String>> = _faenas.asStateFlow()

    /** Exito(nombre) cuando el formulario está listo. En "crear" el nombre va vacío. */
    private val _estadoFormulario = MutableStateFlow<EstadoCarga<String>>(EstadoCarga.Cargando)
    val estadoFormulario: StateFlow<EstadoCarga<String>> = _estadoFormulario.asStateFlow()

    private var idEdicion: String? = null

    fun prepararFormulario(id: String?) {
        idEdicion = id
        _errores.value = ErroresUsuario()
        viewModelScope.launch {
            _estadoFormulario.value = EstadoCarga.Cargando
            _estadoFormulario.value = ejecutarCarga {
                _faenas.value = repo.obtenerFaenas().map { it.nombre }
                if (id == null) {
                    _formulario.value = FormularioUsuario()
                    ""
                } else {
                    repo.obtenerUsuario(id)?.also { _formulario.value = it.aFormulario() }?.nombre
                }
            }
        }
    }

    fun actualizarFormulario(nuevo: FormularioUsuario) {
        _formulario.value = nuevo
        // Tras un primer intento fallido, se revalida en vivo para limpiar los errores
        if (!_errores.value.esValido) _errores.value = ValidacionesAdmin.validarUsuario(nuevo, idEdicion != null)
    }

    fun guardar(onExito: () -> Unit) {
        val errores = ValidacionesAdmin.validarUsuario(_formulario.value, idEdicion != null)
        _errores.value = errores
        if (!errores.esValido) return
        val id = idEdicion
        ejecutarAccion(onExito) {
            if (id == null) repo.crearUsuario(_formulario.value) else repo.actualizarUsuario(id, _formulario.value)
        }
    }

    fun desactivar(onExito: () -> Unit) {
        val id = idEdicion ?: return
        ejecutarAccion(onExito) { repo.desactivarUsuario(id) }
    }
}
