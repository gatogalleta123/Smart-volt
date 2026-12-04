package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.RolUsuario
import com.example.smartvolt.model.domain.validarFormatoLogin
import com.example.smartvolt.model.local.preferences.PreferenciasSesion
import com.example.smartvolt.model.navigation.destinoInicial
import com.example.smartvolt.model.repository.auth.AuthRepository
import com.example.smartvolt.model.repository.auth.CredencialesInvalidasException
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.model.repository.supervisor.ProveedorRepositorios
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** El texto de los campos vive en Compose (evita saltos del cursor); aquí solo errores y progreso. */
data class LoginUiState(
    val cargando: Boolean = false,
    val correoInvalido: Boolean = false,
    val passInvalida: Boolean = false,
    val mensajes: List<String> = emptyList(),
    val rolAutenticado: RolUsuario? = null
)

class LoginViewModel(
    private val preferencias: PreferenciasSesion,
    private val authRepository: AuthRepository = ProveedorRepositorios.auth
) : ViewModel() {

    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    fun iniciarSesion(correo: String, password: String) {
        if (_estado.value.cargando) return

        val formato = validarFormatoLogin(correo, password)
        if (!formato.esValido) {
            _estado.update {
                it.copy(
                    correoInvalido = formato.correoInvalido,
                    passInvalida = formato.passInvalida,
                    mensajes = formato.mensajes
                )
            }
            return
        }

        _estado.update {
            it.copy(cargando = true, correoInvalido = false, passInvalida = false, mensajes = emptyList())
        }
        viewModelScope.launch {
            try {
                val sesion = authRepository.iniciarSesion(correo, password)
                if (sesion.rol.destinoInicial() == null) {
                    mostrarError("El rol ${sesion.rol.etiqueta} no tiene acceso a la aplicación móvil.")
                    return@launch
                }
                preferencias.guardarSesion(sesion)
                _estado.update { it.copy(cargando = false, rolAutenticado = sesion.rol) }
            } catch (e: CredencialesInvalidasException) {
                mostrarError(e.message ?: "Correo o contraseña incorrectos.", marcarCampos = true)
            } catch (e: ErrorDeDatosException) {
                mostrarError(e.message ?: "No se pudo iniciar sesión. Intenta nuevamente.")
            }
        }
    }

    private fun mostrarError(mensaje: String, marcarCampos: Boolean = false) {
        _estado.update {
            it.copy(
                cargando = false,
                correoInvalido = marcarCampos,
                passInvalida = marcarCampos,
                mensajes = listOf(mensaje)
            )
        }
    }

    fun limpiarErrorCorreo() = _estado.update { it.copy(correoInvalido = false) }

    fun limpiarErrorPass() = _estado.update { it.copy(passInvalida = false) }

    fun cerrarErrores() = _estado.update { it.copy(mensajes = emptyList()) }

    /** La vista ya navegó: evita volver a navegar al recomponer. */
    fun navegacionConsumida() = _estado.update { it.copy(rolAutenticado = null) }
}