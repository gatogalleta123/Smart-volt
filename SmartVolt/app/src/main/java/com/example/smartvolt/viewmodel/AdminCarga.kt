package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.EstadoCarga
import com.example.smartvolt.model.repository.ReglaNegocioException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

/**
 * Ejecuta una carga y la traduce a EstadoCarga:
 * null / lista vacía => Vacio, IOException => SinConexion, otro error => Fallo.
 */
suspend fun <T : Any> ejecutarCarga(bloque: suspend () -> T?): EstadoCarga<T> =
    try {
        val datos = bloque()
        if (datos == null || (datos is Collection<*> && datos.isEmpty())) EstadoCarga.Vacio
        else EstadoCarga.Exito(datos)
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        EstadoCarga.SinConexion
    } catch (e: Exception) {
        EstadoCarga.Fallo(e.message ?: "Error desconocido")
    }

/** Mensaje de error que la UI muestra en un diálogo. */
data class MensajeAdmin(val titulo: String, val texto: String)

/** Base para ViewModels con acciones de escritura (POST/PUT/DELETE). */
abstract class AdminBaseViewModel : ViewModel() {

    private val _guardando = MutableStateFlow(false)
    val guardando: StateFlow<Boolean> = _guardando.asStateFlow()

    private val _mensaje = MutableStateFlow<MensajeAdmin?>(null)
    val mensaje: StateFlow<MensajeAdmin?> = _mensaje.asStateFlow()

    fun descartarMensaje() { _mensaje.value = null }

    protected fun ejecutarAccion(onExito: () -> Unit = {}, accion: suspend () -> Unit) {
        viewModelScope.launch {
            _guardando.value = true
            try {
                accion()
                onExito()
            } catch (e: CancellationException) {
                throw e
            } catch (e: ReglaNegocioException) {
                _mensaje.value = MensajeAdmin(e.titulo, e.message ?: "")
            } catch (e: IOException) {
                _mensaje.value = MensajeAdmin("Sin conexión", "Revisa tu conexión e inténtalo otra vez.")
            } catch (e: Exception) {
                _mensaje.value = MensajeAdmin("No se pudo completar", "Ocurrió un error inesperado. Inténtalo otra vez.")
            } finally {
                _guardando.value = false
            }
        }
    }
}
