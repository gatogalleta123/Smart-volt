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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvolt.model.domain.FiltroNotificacion
import com.example.smartvolt.model.domain.Notificacion
import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import com.example.smartvolt.ui.components.botones.BotonContorno
import com.example.smartvolt.ui.components.comunes.CargandoIndicador
import com.example.smartvolt.ui.components.comunes.ErrorReintentar
import com.example.smartvolt.ui.components.encabezados.HeaderSupervisor
import com.example.smartvolt.ui.components.filtros.FiltroChips
import com.example.smartvolt.ui.components.notificaciones.TarjetaNotificacion
import com.example.smartvolt.ui.theme.AzulRey
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.ui.util.etiquetaDia
import com.example.smartvolt.ui.util.fechaGrupo
import com.example.smartvolt.viewmodel.NotificacionesUiState
import com.example.smartvolt.viewmodel.NotificacionesViewModel
import com.example.smartvolt.viewmodel.fabricaViewModel

/** Versión con estado. */
@Composable
fun NotificacionesView(
    onMenuClick: () -> Unit = {},
    onEscanearQr: () -> Unit = {},
    viewModel: NotificacionesViewModel = viewModel(
        factory = fabricaViewModel { NotificacionesViewModel() }
    )
) {
    val estado by viewModel.estado.collectAsState()

    NotificacionesContent(
        estado = estado,
        onCambiarFiltro = viewModel::cambiarFiltro,
        onNotificacionClick = viewModel::marcarComoLeida,
        onMarcarTodas = viewModel::marcarTodasComoLeidas,
        onMenuClick = onMenuClick,
        onEscanearQr = onEscanearQr,
        onReintentar = viewModel::cargar
    )
}

/** Versión sin ViewModel: solo estado y eventos. Es la que se previsualiza. */
@Composable
fun NotificacionesContent(
    estado: NotificacionesUiState,
    onCambiarFiltro: (FiltroNotificacion) -> Unit,
    onNotificacionClick: (Notificacion) -> Unit,
    onMarcarTodas: () -> Unit,
    onMenuClick: () -> Unit,
    onEscanearQr: () -> Unit,
    onReintentar: () -> Unit
) {
    val grupos = estado.grupos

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
                nombre = estado.supervisor?.nombre?.substringBefore(" ") ?: "Supervisor",
                onMenuClick = onMenuClick,
                onQrClick = onEscanearQr
            )
        }

        when {
            estado.cargando && estado.notificaciones.isEmpty() ->
                CargandoIndicador(modifier = Modifier.fillMaxSize())

            estado.error != null ->
                ErrorReintentar(
                    mensaje = estado.error,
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
                        text = "Notificaciones",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (estado.sinLeer) {
                                0 -> "Todo al día"
                                else -> "${estado.sinLeer} sin leer"
                            },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextoPrincipal
                        )
                        BotonContorno(
                            texto = "Marcar como leídas",
                            onClick = onMarcarTodas,
                            enabled = estado.sinLeer > 0
                        )
                    }
                }
                estado.errorAccion?.let { mensaje ->
                    item(key = "error_accion") {
                        Text(text = mensaje, fontSize = 13.sp, color = Error)
                    }
                }
                item {
                    FiltroChips(
                        opciones = FiltroNotificacion.entries,
                        seleccionada = estado.filtro,
                        etiqueta = { it.etiqueta },
                        onSeleccionar = onCambiarFiltro
                    )
                }

                if (grupos.isEmpty()) {
                    item(key = "sin_notificaciones") {
                        Text(
                            text = "No hay notificaciones en esta categoría.",
                            fontSize = 14.sp,
                            color = TextoSecundario,
                            modifier = Modifier.animateItem()
                        )
                    }
                }

                grupos.forEach { (fechaIso, notificaciones) ->
                    item(key = "grupo_$fechaIso") {
                        Text(
                            text = fechaGrupo(fechaIso, estado.hoyIso),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextoPrincipal,
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .animateItem()
                        )
                    }
                    items(notificaciones, key = { it.id }) { notificacion ->
                        TarjetaNotificacion(
                            notificacion = notificacion,
                            etiquetaFecha = "${etiquetaDia(notificacion.fechaIso, estado.hoyIso)} · ${notificacion.hora}",
                            onClick = { onNotificacionClick(notificacion) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun NotificacionesContentPreview() {
    SmartVoltTheme(dynamicColor = false) {
        NotificacionesContent(
            estado = NotificacionesUiState(
                cargando = false,
                supervisor = DatosMockSupervisor.supervisor,
                notificaciones = DatosMockSupervisor.notificaciones,
                hoyIso = DatosMockSupervisor.FECHA_HOY
            ),
            onCambiarFiltro = {},
            onNotificacionClick = {},
            onMarcarTodas = {},
            onMenuClick = {},
            onEscanearQr = {},
            onReintentar = {}
        )
    }
}