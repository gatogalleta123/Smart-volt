package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartvolt.model.domain.EstadoDiaAsistencia
import com.example.smartvolt.model.domain.FiltroEstadoMarca
import com.example.smartvolt.model.domain.MarcaPersonal
import com.example.smartvolt.model.domain.NOMBRES_MES
import com.example.smartvolt.model.domain.ResumenPeriodo
import com.example.smartvolt.model.domain.TrabajadorFaena
import com.example.smartvolt.model.domain.diasEnMes
import com.example.smartvolt.model.domain.filtrarMarcas
import com.example.smartvolt.model.domain.isoDe
import com.example.smartvolt.model.domain.partesDeIso
import com.example.smartvolt.model.repository.supervisor.AsistenciaSupervisorRepository
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.model.repository.supervisor.PersonalRepository
import com.example.smartvolt.model.repository.supervisor.ProveedorRepositorios
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistorialUiState(
    val cargando: Boolean = true,
    val anio: Int = 0,
    val mes: Int = 0, // 0..11
    val diaSeleccionado: Int? = null,
    val hoyIso: String = "",
    val estadosDia: Map<Int, EstadoDiaAsistencia> = emptyMap(),
    val resumen: ResumenPeriodo? = null,
    val personal: List<TrabajadorFaena> = emptyList(),
    val marcasDelDia: List<MarcaPersonal> = emptyList(),
    val trabajadorFiltro: TrabajadorFaena? = null,
    val estadoFiltro: FiltroEstadoMarca = FiltroEstadoMarca.TODOS,
    val error: String? = null,
    val errorMarcas: String? = null
) {
    val tituloMes: String get() = "${NOMBRES_MES.getOrElse(mes) { "" }} $anio"

    /** Número de día de "hoy" si el mes mostrado es el mes actual. */
    val diaHoy: Int?
        get() = partesDeIso(hoyIso)?.takeIf { it.first == anio && it.second == mes }?.third

    val fechaSeleccionadaIso: String?
        get() = diaSeleccionado?.let { isoDe(anio, mes, it) }

    val marcasFiltradas: List<MarcaPersonal>
        get() = marcasDelDia.filtrarMarcas(trabajadorFiltro?.id, estadoFiltro)
}

class HistorialAsistenciaViewModel(
    private val personalRepository: PersonalRepository = ProveedorRepositorios.personal,
    private val asistenciaRepository: AsistenciaSupervisorRepository = ProveedorRepositorios.asistencia,
    private val fechaHoyIso: () -> String = ProveedorRepositorios.fechaHoyIso
) : ViewModel() {

    private val _estado = MutableStateFlow(HistorialUiState())
    val estado: StateFlow<HistorialUiState> = _estado.asStateFlow()

    private var jobMes: Job? = null
    private var jobDia: Job? = null

    init {
        cargar()
    }

    fun cargar() {
        val hoy = fechaHoyIso()
        val partes = partesDeIso(hoy)
        if (partes == null) {
            _estado.update { it.copy(cargando = false, error = "No se pudo leer la fecha de hoy") }
            return
        }
        _estado.update { it.copy(hoyIso = hoy) }
        cargarMes(partes.first, partes.second, partes.third)
    }

    fun mesAnterior() = desplazarMes(-1)

    fun mesSiguiente() = desplazarMes(1)

    private fun desplazarMes(delta: Int) {
        val actual = _estado.value
        val total = actual.anio * 12 + actual.mes + delta
        val anio = total / 12
        val mes = total % 12
        val hoy = partesDeIso(actual.hoyIso)
        // En el mes actual se selecciona hoy; en otros meses el usuario elige el día
        val dia = hoy?.takeIf { it.first == anio && it.second == mes }?.third
        cargarMes(anio, mes, dia)
    }

    private fun cargarMes(anio: Int, mes: Int, dia: Int?) {
        jobMes?.cancel()
        jobDia?.cancel()
        _estado.update {
            it.copy(
                cargando = true, error = null, errorMarcas = null,
                anio = anio, mes = mes, diaSeleccionado = dia
            )
        }
        jobMes = viewModelScope.launch {
            try {
                val hoy = partesDeIso(_estado.value.hoyIso)
                val esMesActual = hoy != null && hoy.first == anio && hoy.second == mes
                val ultimoDia = if (esMesActual) hoy!!.third else diasEnMes(anio, mes)
                val desde = isoDe(anio, mes, 1)
                val hasta = isoDe(anio, mes, ultimoDia)

                coroutineScope {
                    val estados = async { asistenciaRepository.obtenerEstadosCalendario(anio, mes) }
                    val resumen = async { asistenciaRepository.obtenerResumenPeriodo(desde, hasta) }
                    val personal = async { personalRepository.obtenerPersonal() }
                    val marcas = async {
                        if (dia != null) asistenciaRepository.obtenerMarcasDelDia(isoDe(anio, mes, dia))
                        else emptyList<MarcaPersonal>()
                    }
                    _estado.update {
                        it.copy(
                            cargando = false,
                            estadosDia = estados.await(),
                            resumen = resumen.await(),
                            personal = personal.await(),
                            marcasDelDia = marcas.await()
                        )
                    }
                }
            } catch (e: ErrorDeDatosException) {
                _estado.update {
                    it.copy(cargando = false, error = e.message ?: "No se pudo cargar el historial")
                }
            }
        }
    }

    fun seleccionarDia(dia: Int) {
        val actual = _estado.value
        jobDia?.cancel()
        _estado.update { it.copy(diaSeleccionado = dia, errorMarcas = null) }
        jobDia = viewModelScope.launch {
            try {
                val marcas = asistenciaRepository.obtenerMarcasDelDia(isoDe(actual.anio, actual.mes, dia))
                _estado.update { it.copy(marcasDelDia = marcas) }
            } catch (e: ErrorDeDatosException) {
                _estado.update {
                    it.copy(
                        marcasDelDia = emptyList(),
                        errorMarcas = e.message ?: "No se pudieron cargar las marcas"
                    )
                }
            }
        }
    }

    fun cambiarTrabajador(trabajador: TrabajadorFaena?) =
        _estado.update { it.copy(trabajadorFiltro = trabajador) }

    fun cambiarEstado(filtro: FiltroEstadoMarca) =
        _estado.update { it.copy(estadoFiltro = filtro) }
}