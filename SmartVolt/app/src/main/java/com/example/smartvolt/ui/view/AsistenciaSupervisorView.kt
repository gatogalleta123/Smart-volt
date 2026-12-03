package com.example.smartvolt.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvolt.model.domain.FiltroAsistencia
import com.example.smartvolt.model.domain.ResumenAsistencia
import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import com.example.smartvolt.ui.components.botones.BotonContorno
import com.example.smartvolt.ui.components.comunes.CargandoIndicador
import com.example.smartvolt.ui.components.comunes.ErrorReintentar
import com.example.smartvolt.ui.components.contadores.FilaContadores
import com.example.smartvolt.ui.components.contadores.TarjetaContador
import com.example.smartvolt.ui.components.encabezados.HeaderSupervisor
import com.example.smartvolt.ui.components.filtros.CampoBusqueda
import com.example.smartvolt.ui.components.filtros.FiltroChips
import com.example.smartvolt.ui.components.personal.AccionesEstadoTrabajador
import com.example.smartvolt.ui.components.personal.FilaTrabajador
import com.example.smartvolt.ui.components.personal.estadoEnAsistencia
import com.example.smartvolt.ui.components.personal.subtituloAsistencia
import com.example.smartvolt.ui.theme.Advertencia
import com.example.smartvolt.ui.theme.AzulRey
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.Exito
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.ui.util.fechaLarga
import com.example.smartvolt.viewmodel.AsistenciaSupervisorUiState
import com.example.smartvolt.viewmodel.AsistenciaSupervisorViewModel
import com.example.smartvolt.viewmodel.fabricaViewModel

/** Versión con estado. */
@Composable
fun AsistenciaSupervisorView(
    onTrabajadorClick: (String) -> Unit = {},
    onRevisionesPendientes: () -> Unit = {},
    onVerHistorial: () -> Unit = {},
    onMenuClick: () -> Unit = {},
    onEscanearQr: () -> Unit = {},
    viewModel: AsistenciaSupervisorViewModel = viewModel(
        factory = fabricaViewModel { AsistenciaSupervisorViewModel() }
    )
) {
    val estado by viewModel.estado.collectAsState()
    // El texto del campo vive en Compose (evita saltos del cursor); el ViewModel filtra
    var busqueda by rememberSaveable { mutableStateOf(estado.busqueda) }

    AsistenciaSupervisorContent(
        estado = estado,
        busqueda = busqueda,
        onCambiarBusqueda = {
            busqueda = it
            viewModel.cambiarBusqueda(it)
        },
        onCambiarFiltro = viewModel::cambiarFiltro,
        onTrabajadorClick = onTrabajadorClick,
        onRevisionesPendientes = onRevisionesPendientes,
        onVerHistorial = onVerHistorial,
        onMenuClick = onMenuClick,
        onEscanearQr = onEscanearQr,
        onReintentar = viewModel::cargar
    )
}

/** Versión sin ViewModel: solo estado y eventos. Es la que se previsualiza. */
@Composable
fun AsistenciaSupervisorContent(
    estado: AsistenciaSupervisorUiState,
    busqueda: String,
    onCambiarBusqueda: (String) -> Unit,
    onCambiarFiltro: (FiltroAsistencia) -> Unit,
    onTrabajadorClick: (String) -> Unit,
    onRevisionesPendientes: () -> Unit,
    onVerHistorial: () -> Unit,
    onMenuClick: () -> Unit,
    onEscanearQr: () -> Unit,
    onReintentar: () -> Unit
) {
    val supervisor = estado.supervisor
    val resumen = estado.resumen
    val filtrados = estado.personalFiltrado

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPrincipal)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AzulRey)
                .statusBarsPadding()
        ) {
            HeaderSupervisor(
                nombre = supervisor?.nombre?.substringBefore(" ") ?: "Supervisor",
                onMenuClick = onMenuClick,
                onQrClick = onEscanearQr
            )
        }

        when {
            estado.cargando && resumen == null ->
                CargandoIndicador(modifier = Modifier.fillMaxSize())

            supervisor == null || resumen == null ->
                ErrorReintentar(
                    mensaje = estado.error ?: "No se pudo cargar la asistencia",
                    onReintentar = onReintentar,
                    modifier = Modifier.fillMaxSize()
                )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Asistencia",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Column {
                        Text(
                            text = supervisor.faena.nombre,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextoPrincipal
                        )
                        Text(text = fechaLarga(estado.fechaIso), fontSize = 14.sp, color = TextoSecundario)
                    }
                }
                item {
                    FilaContadores {
                        TarjetaContador(resumen.presentes, "Presentes", Exito, Modifier.weight(1f))
                        TarjetaContador(resumen.faltantes, "Faltantes", Error, Modifier.weight(1f))
                        TarjetaContador(resumen.porRevisar, "Por revisar", Advertencia, Modifier.weight(1f))
                    }
                }
                item { CampoBusqueda(valor = busqueda, onCambio = onCambiarBusqueda) }
                item {
                    FiltroChips(
                        opciones = FiltroAsistencia.entries,
                        seleccionada = estado.filtro,
                        etiqueta = { it.etiqueta },
                        onSeleccionar = onCambiarFiltro
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BotonContorno(
                            texto = "Revisiones pendientes",
                            onClick = onRevisionesPendientes,
                            modifier = Modifier.weight(1f)
                        )
                        BotonContorno(
                            texto = "Ver historial",
                            onClick = onVerHistorial,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Personal de hoy",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextoPrincipal
                        )
                        Text(
                            text = "${filtrados.size} de ${estado.personal.size}",
                            fontSize = 14.sp,
                            color = TextoSecundario
                        )
                    }
                }
                if (filtrados.isEmpty()) {
                    item(key = "sin_resultados") {
                        Text(
                            text = "No hay trabajadores que coincidan con la búsqueda.",
                            fontSize = 14.sp,
                            color = TextoSecundario,
                            modifier = Modifier.animateItem()
                        )
                    }
                }
                items(filtrados, key = { it.id }) { trabajador ->
                    FilaTrabajador(
                        nombre = trabajador.nombre,
                        subtitulo = trabajador.subtituloAsistencia(),
                        onClick = { onTrabajadorClick(trabajador.id) },
                        modifier = Modifier.animateItem()
                    ) {
                        AccionesEstadoTrabajador(trabajador.estadoEnAsistencia())
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AsistenciaSupervisorContentPreview() {
    SmartVoltTheme(dynamicColor = false) {
        AsistenciaSupervisorContent(
            estado = AsistenciaSupervisorUiState(
                cargando = false,
                supervisor = DatosMockSupervisor.supervisor,
                resumen = ResumenAsistencia(asignados = 15, presentes = 12, faltantes = 3, porRevisar = 5),
                personal = DatosMockSupervisor.personal,
                fechaIso = DatosMockSupervisor.FECHA_HOY
            ),
            busqueda = "",
            onCambiarBusqueda = {},
            onCambiarFiltro = {},
            onTrabajadorClick = {},
            onRevisionesPendientes = {},
            onVerHistorial = {},
            onMenuClick = {},
            onEscanearQr = {},
            onReintentar = {}
        )
    }
}