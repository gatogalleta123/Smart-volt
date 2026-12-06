package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.local.preferences.PreferenciasSesion
import com.example.smartvolt.model.navigation.Destinos
import com.example.smartvolt.model.navigation.destinoInicial
import com.example.smartvolt.model.remote.SesionAutenticada
import com.example.smartvolt.model.repository.health.HealthRepository
import com.example.smartvolt.model.repository.health.RemoteHealthRepository
import com.example.smartvolt.model.repository.health.ResultadoDisponibilidad
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

enum class FasePreparacion {
    INICIANDO,
    ESPERANDO,
    DEMORA_PROLONGADA,
    ERROR
}

data class PreparacionServidorUiState(
    val fase: FasePreparacion = FasePreparacion.INICIANDO,
    val mensaje: String = "Estamos iniciando nuestro servidor. Esto puede tardar unos minutos.",
    val estadoServidor: String = "Iniciando",
    val cargando: Boolean = true,
    val destino: String? = null
)

class PreparacionServidorViewModel(
    private val preferencias: PreferenciasSesion,
    private val healthRepository: HealthRepository = RemoteHealthRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(PreparacionServidorUiState())
    val estado: StateFlow<PreparacionServidorUiState> = _estado.asStateFlow()

    private var sondeo: Job? = null

    init {
        iniciarSondeo()
    }

    fun reintentar() {
        if (_estado.value.fase != FasePreparacion.DEMORA_PROLONGADA &&
            _estado.value.fase != FasePreparacion.ERROR
        ) return
        iniciarSondeo(reiniciar = true)
    }

    fun navegacionConsumida() {
        _estado.update { it.copy(destino = null) }
    }

    private fun iniciarSondeo(reiniciar: Boolean = false) {
        if (!reiniciar && sondeo?.isActive == true) return

        val sondeoAnterior = sondeo
        if (reiniciar) sondeoAnterior?.cancel()
        sondeo = viewModelScope.launch {
            sondeoAnterior?.join()
            comprobarHastaDisponible()
        }
    }

    private suspend fun comprobarHastaDisponible() {
        val inicio = System.nanoTime()
        var intento = 0

        while (true) {
            val faseActual = if (intento == 0) {
                FasePreparacion.INICIANDO
            } else if (tiempoTranscurrido(inicio) >= TIEMPO_DEMORA_PROLONGADA_MS) {
                FasePreparacion.DEMORA_PROLONGADA
            } else {
                FasePreparacion.ESPERANDO
            }
            actualizarFase(faseActual)

            val resultado = try {
                healthRepository.comprobarDisponibilidad()
            } catch (error: CancellationException) {
                throw error
            } catch (error: IOException) {
                ResultadoDisponibilidad.TemporalmenteNoDisponible
            } catch (error: Exception) {
                mostrarError("No pudimos verificar el servicio. Puedes volver a intentarlo.")
                return
            }

            when (resultado) {
                ResultadoDisponibilidad.Disponible -> {
                    try {
                        val sesion = preferencias.sesion.first()
                        SesionAutenticada.actual = sesion
                        _estado.update {
                            it.copy(
                                cargando = false,
                                destino = sesion?.rol?.destinoInicial()?.ruta ?: Destinos.Login.ruta
                            )
                        }
                    } catch (error: CancellationException) {
                        throw error
                    } catch (error: Exception) {
                        mostrarError("El servicio está disponible, pero no pudimos recuperar la sesión guardada. Vuelve a intentarlo.")
                    }
                    return
                }

                ResultadoDisponibilidad.TemporalmenteNoDisponible -> {
                    val fase = if (tiempoTranscurrido(inicio) >= TIEMPO_DEMORA_PROLONGADA_MS) {
                        FasePreparacion.DEMORA_PROLONGADA
                    } else {
                        FasePreparacion.ESPERANDO
                    }
                    actualizarFase(fase)
                    delay(intervaloSondeoMs(intento))
                    intento++
                }

                is ResultadoDisponibilidad.Error -> {
                    mostrarError(resultado.mensaje)
                    return
                }
            }
        }
    }

    private fun actualizarFase(fase: FasePreparacion) {
        val (mensaje, estadoServidor) = when (fase) {
            FasePreparacion.INICIANDO ->
                "Estamos iniciando nuestro servidor. Esto puede tardar unos minutos." to "Iniciando"
            FasePreparacion.ESPERANDO ->
                "Estamos verificando la disponibilidad del servicio." to "Esperando conexión"
            FasePreparacion.DEMORA_PROLONGADA ->
                "El servidor está tardando más de lo habitual. Seguimos intentando establecer conexión." to
                    "Demora prolongada"
            FasePreparacion.ERROR ->
                _estado.value.mensaje to "Error de conexión"
        }
        _estado.update {
            it.copy(fase = fase, mensaje = mensaje, estadoServidor = estadoServidor, cargando = true)
        }
    }

    private fun mostrarError(mensaje: String) {
        _estado.update {
            it.copy(
                fase = FasePreparacion.ERROR,
                mensaje = mensaje,
                estadoServidor = "Error de conexión",
                cargando = false
            )
        }
    }

    private fun tiempoTranscurrido(inicio: Long): Long =
        (System.nanoTime() - inicio) / 1_000_000

    private fun intervaloSondeoMs(intento: Int): Long =
        INTERVALOS_SONDEO_MS[intento.coerceAtMost(INTERVALOS_SONDEO_MS.lastIndex)]

    private companion object {
        const val TIEMPO_DEMORA_PROLONGADA_MS = 60_000L
        val INTERVALOS_SONDEO_MS = listOf(5_000L, 10_000L, 20_000L, 30_000L)
    }
}
