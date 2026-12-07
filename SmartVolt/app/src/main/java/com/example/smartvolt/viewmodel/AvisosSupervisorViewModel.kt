package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.remote.RetrofitClient
import com.example.smartvolt.model.remote.SesionAutenticada
import com.example.smartvolt.model.remote.api.AvisoApiService
import com.example.smartvolt.model.remote.dto.AvisoResponse
import com.example.smartvolt.model.remote.dto.CrearAvisoRequest
import com.google.gson.JsonParseException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

data class AvisosSupervisorUiState(
    val cargando: Boolean = true,
    val guardando: Boolean = false,
    val avisos: List<AvisoResponse> = emptyList(),
    val titulo: String = "",
    val mensaje: String = "",
    val formularioVisible: Boolean = false,
    val error: String? = null,
    val confirmacion: String? = null
)

class AvisosSupervisorViewModel(
    private val api: AvisoApiService = RetrofitClient.avisoApi,
    private val obtenerFaenaId: () -> Long? = { SesionAutenticada.actual?.faenaId }
) : ViewModel() {

    private val _estado = MutableStateFlow(AvisosSupervisorUiState())
    val estado: StateFlow<AvisosSupervisorUiState> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            try {
                val response = api.obtenerAvisosPorFaena(faenaId())
                if (!response.isSuccessful) {
                    throw IOException("El servidor rechazó la consulta de avisos (HTTP ${response.code()}).")
                }
                val avisos = response.body()
                    ?: throw IOException("El servidor devolvió una respuesta vacía.")
                _estado.update { it.copy(cargando = false, avisos = avisos) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: IOException) {
                _estado.update {
                    it.copy(cargando = false, error = error.message ?: "No se pudieron cargar los avisos.")
                }
            } catch (error: JsonParseException) {
                _estado.update {
                    it.copy(cargando = false, error = "El servidor devolvió una respuesta de avisos inválida.")
                }
            }
        }
    }

    fun abrirFormulario() {
        _estado.update {
            it.copy(
                titulo = "",
                mensaje = "",
                formularioVisible = true,
                error = null,
                confirmacion = null
            )
        }
    }

    fun cerrarFormulario() {
        _estado.update { it.copy(formularioVisible = false, error = null) }
    }

    fun cambiarTitulo(valor: String) = _estado.update { it.copy(titulo = valor, error = null) }

    fun cambiarMensaje(valor: String) = _estado.update { it.copy(mensaje = valor, error = null) }

    fun enviar() {
        val actual = _estado.value
        if (actual.guardando) return
        val titulo = actual.titulo.trim()
        val mensaje = actual.mensaje.trim()
        if (titulo.isEmpty() || mensaje.isEmpty()) {
            _estado.update { it.copy(error = "Completa el título y el mensaje del aviso.") }
            return
        }
        if (titulo.length > 150 || mensaje.length > 1000) {
            _estado.update { it.copy(error = "El título admite hasta 150 caracteres y el mensaje hasta 1000.") }
            return
        }

        _estado.update { it.copy(guardando = true, error = null, confirmacion = null) }
        viewModelScope.launch {
            try {
                val response = api.crearAviso(
                    CrearAvisoRequest(
                        faenaId = faenaId(),
                        titulo = titulo,
                        mensaje = mensaje
                    )
                )
                if (!response.isSuccessful) {
                    throw IOException("El servidor rechazó el aviso (HTTP ${response.code()}).")
                }
                val aviso = response.body()
                    ?: throw IOException("El servidor no confirmó el aviso creado.")
                _estado.update {
                    it.copy(
                        guardando = false,
                        formularioVisible = false,
                        avisos = listOf(aviso) + it.avisos,
                        titulo = "",
                        mensaje = "",
                        confirmacion = "Aviso publicado para la faena."
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: IOException) {
                _estado.update {
                    it.copy(guardando = false, error = error.message ?: "No se pudo publicar el aviso.")
                }
            } catch (error: JsonParseException) {
                _estado.update {
                    it.copy(guardando = false, error = "El servidor devolvió una confirmación inválida.")
                }
            }
        }
    }

    private fun faenaId(): Long = obtenerFaenaId()
        ?: throw IOException("La sesión no contiene una faena asignada.")
}
