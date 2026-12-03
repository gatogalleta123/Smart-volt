package com.example.smartvolt.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvolt.model.domain.FiltroIncidencia
import com.example.smartvolt.model.domain.Incidencia
import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import com.example.smartvolt.ui.components.comunes.CargandoIndicador
import com.example.smartvolt.ui.components.comunes.ErrorReintentar
import com.example.smartvolt.ui.components.encabezados.EncabezadoConVolver
import com.example.smartvolt.ui.components.filtros.FiltroChips
import com.example.smartvolt.ui.components.incidencias.DetalleIncidenciaDialog
import com.example.smartvolt.ui.components.incidencias.IconoAlerta
import com.example.smartvolt.ui.components.incidencias.TarjetaIncidencia
import com.example.smartvolt.ui.theme.Borde
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.viewmodel.RevisionesPendientesViewModel
import com.example.smartvolt.viewmodel.RevisionesUiState
import com.example.smartvolt.viewmodel.fabricaViewModel

/** Versión con estado. [onRevisarTrabajador] abre el detalle del trabajador. */
@Composable
fun RevisionesPendientesView(
    onVolver: () -> Unit,
    onRevisarTrabajador: (String) -> Unit,
    viewModel: RevisionesPendientesViewModel = viewModel(
        factory = fabricaViewModel { RevisionesPendientesViewModel() }
    )
) {
    val estado by viewModel.estado.collectAsState()

    RevisionesPendientesContent(
        estado = estado,
        onVolver = onVolver,
        onCambiarFiltro = viewModel::cambiarFiltro,
        onSeleccionar = viewModel::seleccionar,
        onCerrarDetalle = viewModel::cerrarDetalle,
        onRevisarTrabajador = onRevisarTrabajador,
        onReintentar = viewModel::cargar
    )
}

@Composable
fun RevisionesPendientesContent(
    estado: RevisionesUiState,
    onVolver: () -> Unit,
    onCambiarFiltro: (FiltroIncidencia) -> Unit,
    onSeleccionar: (Incidencia) -> Unit,
    onCerrarDetalle: () -> Unit,
    onRevisarTrabajador: (String) -> Unit,
    onReintentar: () -> Unit
) {
    val filtradas = estado.filtradas

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPrincipal)
    ) {
        EncabezadoConVolver(titulo = "Revisiones pendientes", onVolver = onVolver)

        when {
            estado.cargando && estado.incidencias.isEmpty() ->
                CargandoIndicador(modifier = Modifier.fillMaxSize())

            estado.error != null ->
                ErrorReintentar(
                    mensaje = estado.error,
                    onReintentar = onReintentar,
                    modifier = Modifier.fillMaxSize()
                )

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { TarjetaResumenRevisiones(total = estado.incidencias.size) }
                item {
                    FiltroChips(
                        opciones = FiltroIncidencia.entries,
                        seleccionada = estado.filtro,
                        etiqueta = { it.etiqueta },
                        onSeleccionar = onCambiarFiltro
                    )
                }
                item {
                    Text(
                        text = "Registros por revisar",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextoPrincipal,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                if (filtradas.isEmpty()) {
                    item(key = "sin_registros") {
                        Text(
                            text = "No hay registros en esta categoría.",
                            fontSize = 14.sp,
                            color = TextoSecundario,
                            modifier = Modifier.animateItem()
                        )
                    }
                }
                items(filtradas, key = { it.id }) { incidencia ->
                    TarjetaIncidencia(
                        incidencia = incidencia,
                        onClick = { onSeleccionar(incidencia) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }

    estado.seleccionada?.let { incidencia ->
        DetalleIncidenciaDialog(
            incidencia = incidencia,
            onRevisar = {
                onCerrarDetalle()
                onRevisarTrabajador(incidencia.trabajadorId)
            },
            onVolver = onCerrarDetalle
        )
    }
}

@Composable
private fun TarjetaResumenRevisiones(total: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Borde, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.Top
        ) {
            IconoAlerta(tamano = 24.dp)
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = when (total) {
                        0 -> "Sin registros pendientes"
                        1 -> "1 registro pendiente"
                        else -> "$total registros pendientes"
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoPrincipal
                )
                Text(
                    text = "Revisa cada marca de forma manual.",
                    fontSize = 13.sp,
                    color = TextoSecundario
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RevisionesPendientesContentPreview() {
    SmartVoltTheme(dynamicColor = false) {
        RevisionesPendientesContent(
            estado = RevisionesUiState(
                cargando = false,
                incidencias = DatosMockSupervisor.incidencias
            ),
            onVolver = {},
            onCambiarFiltro = {},
            onSeleccionar = {},
            onCerrarDetalle = {},
            onRevisarTrabajador = {},
            onReintentar = {}
        )
    }
}