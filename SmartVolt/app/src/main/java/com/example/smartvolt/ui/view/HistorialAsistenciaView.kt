package com.example.smartvolt.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvolt.model.domain.EstadoDiaAsistencia
import com.example.smartvolt.model.domain.FiltroEstadoMarca
import com.example.smartvolt.model.domain.ResumenPeriodo
import com.example.smartvolt.model.domain.TrabajadorFaena
import com.example.smartvolt.model.domain.etiquetaCorta
import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import com.example.smartvolt.ui.components.asistencia.FilaMarcaRegistro
import com.example.smartvolt.ui.components.calendario.CalendarioHistorialCard
import com.example.smartvolt.ui.components.comunes.CargandoIndicador
import com.example.smartvolt.ui.components.comunes.ErrorReintentar
import com.example.smartvolt.ui.components.contadores.FilaContadores
import com.example.smartvolt.ui.components.contadores.TarjetaContador
import com.example.smartvolt.ui.components.encabezados.EncabezadoConVolver
import com.example.smartvolt.ui.components.filtros.FiltroDesplegable
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.Exito
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.ui.util.fechaCorta
import com.example.smartvolt.ui.util.fechaPeriodo
import com.example.smartvolt.viewmodel.HistorialAsistenciaViewModel
import com.example.smartvolt.viewmodel.HistorialUiState
import com.example.smartvolt.viewmodel.fabricaViewModel

/** Versión con estado. */
@Composable
fun HistorialAsistenciaView(
    onVolver: () -> Unit,
    onTrabajadorClick: (String) -> Unit = {},
    viewModel: HistorialAsistenciaViewModel = viewModel(
        factory = fabricaViewModel { HistorialAsistenciaViewModel() }
    )
) {
    val estado by viewModel.estado.collectAsState()

    HistorialAsistenciaContent(
        estado = estado,
        onVolver = onVolver,
        onMesAnterior = viewModel::mesAnterior,
        onMesSiguiente = viewModel::mesSiguiente,
        onSeleccionarDia = viewModel::seleccionarDia,
        onCambiarTrabajador = viewModel::cambiarTrabajador,
        onCambiarEstado = viewModel::cambiarEstado,
        onTrabajadorClick = onTrabajadorClick,
        onReintentar = viewModel::cargar
    )
}

/** Versión sin ViewModel: solo estado y eventos. Es la que se previsualiza. */
@Composable
fun HistorialAsistenciaContent(
    estado: HistorialUiState,
    onVolver: () -> Unit,
    onMesAnterior: () -> Unit,
    onMesSiguiente: () -> Unit,
    onSeleccionarDia: (Int) -> Unit,
    onCambiarTrabajador: (TrabajadorFaena?) -> Unit,
    onCambiarEstado: (FiltroEstadoMarca) -> Unit,
    onTrabajadorClick: (String) -> Unit,
    onReintentar: () -> Unit
) {
    val resumen = estado.resumen
    val marcas = estado.marcasFiltradas
    val opcionesTrabajador: List<TrabajadorFaena?> = listOf(null) + estado.personal

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPrincipal)
    ) {
        EncabezadoConVolver(titulo = "Historial de asistencia", onVolver = onVolver)

        when {
            estado.cargando && resumen == null ->
                CargandoIndicador(modifier = Modifier.fillMaxSize())

            resumen == null ->
                ErrorReintentar(
                    mensaje = estado.error ?: "No se pudo cargar el historial",
                    onReintentar = onReintentar,
                    modifier = Modifier.fillMaxSize()
                )

            else -> {
                if (estado.cargando) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = AzulCorporativo
                    )
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        CalendarioHistorialCard(
                            titulo = estado.tituloMes,
                            anio = estado.anio,
                            mes = estado.mes,
                            estadosDia = estado.estadosDia,
                            diaSeleccionado = estado.diaSeleccionado,
                            diaHoy = estado.diaHoy,
                            onMesAnterior = onMesAnterior,
                            onMesSiguiente = onMesSiguiente,
                            onDiaClick = onSeleccionarDia
                        )
                    }
                    item { TituloHistorial("Período · ${fechaPeriodo(resumen.desdeIso, resumen.hastaIso)}") }
                    item { ContadoresPeriodo(resumen) }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            FiltroDesplegable(
                                opciones = opcionesTrabajador,
                                seleccionada = estado.trabajadorFiltro,
                                etiqueta = { it?.nombre ?: "Todos los trabajadores" },
                                onSeleccionar = onCambiarTrabajador,
                                modifier = Modifier.weight(1f)
                            )
                            FiltroDesplegable(
                                opciones = FiltroEstadoMarca.entries,
                                seleccionada = estado.estadoFiltro,
                                etiqueta = { it.etiqueta },
                                onSeleccionar = onCambiarEstado,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        TituloHistorial(
                            estado.fechaSeleccionadaIso
                                ?.let { "Marcas · ${fechaCorta(it)}" } ?: "Marcas"
                        )
                    }

                    val mensajeVacio = when {
                        estado.errorMarcas != null -> estado.errorMarcas
                        estado.diaSeleccionado == null -> "Selecciona un día del calendario para ver sus marcas."
                        marcas.isEmpty() -> "No hay marcas para este día con los filtros seleccionados."
                        else -> null
                    }
                    if (mensajeVacio != null) {
                        item(key = "sin_marcas") {
                            Text(
                                text = mensajeVacio,
                                fontSize = 14.sp,
                                color = TextoSecundario,
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                    items(marcas, key = { it.marca.id }) { item ->
                        FilaMarcaRegistro(
                            titulo = item.trabajadorNombre,
                            detalle = "${fechaCorta(item.fechaIso)} · ${item.marca.hora} · " +
                                    item.marca.tipo.etiquetaCorta(),
                            estado = item.marca.estado,
                            mostrarIcono = false,
                            modifier = Modifier
                                .animateItem()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onTrabajadorClick(item.trabajadorId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContadoresPeriodo(resumen: ResumenPeriodo) {
    FilaContadores {
        TarjetaContador(resumen.asistidos, "Asistidos", Exito, Modifier.weight(1f))
        TarjetaContador(resumen.ausentes, "Ausentes", Error, Modifier.weight(1f))
        TarjetaContador(
            valor = resumen.porcentajeAsistencia,
            etiqueta = "Asistencia",
            colorValor = AzulCorporativo,
            modifier = Modifier.weight(1f),
            sufijo = " %"
        )
    }
}

@Composable
private fun TituloHistorial(texto: String) {
    Text(
        text = texto,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextoPrincipal,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HistorialAsistenciaContentPreview() {
    SmartVoltTheme(dynamicColor = false) {
        HistorialAsistenciaContent(
            estado = HistorialUiState(
                cargando = false,
                anio = 2026,
                mes = 11,
                diaSeleccionado = 3,
                hoyIso = DatosMockSupervisor.FECHA_HOY,
                estadosDia = mapOf(
                    1 to EstadoDiaAsistencia.ASISTIDO,
                    2 to EstadoDiaAsistencia.ASISTIDO,
                    3 to EstadoDiaAsistencia.HOY
                ),
                resumen = ResumenPeriodo("2026-12-01", "2026-12-03", asistidos = 42, ausentes = 3),
                personal = DatosMockSupervisor.personal,
                marcasDelDia = DatosMockSupervisor.marcasDeHoy
            ),
            onVolver = {},
            onMesAnterior = {},
            onMesSiguiente = {},
            onSeleccionarDia = {},
            onCambiarTrabajador = {},
            onCambiarEstado = {},
            onTrabajadorClick = {},
            onReintentar = {}
        )
    }
}