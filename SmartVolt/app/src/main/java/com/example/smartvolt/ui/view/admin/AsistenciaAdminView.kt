package com.example.smartvolt.ui.view.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.ViewList
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvolt.model.domain.AsistenciaDia
import com.example.smartvolt.model.domain.EstadoDiaAsistencia
import com.example.smartvolt.model.domain.FiltroAsistenciaAdmin
import com.example.smartvolt.model.domain.FormatoAdmin
import com.example.smartvolt.model.domain.datosOrNull
import com.example.smartvolt.ui.components.admin.CampoAdmin
import com.example.smartvolt.ui.components.admin.ContenidoConEstado
import com.example.smartvolt.ui.components.admin.DetalleAsistenciasAdminSheet
import com.example.smartvolt.ui.components.admin.EncabezadoPantallaAdmin
import com.example.smartvolt.ui.components.admin.FiltroPildorasAdmin
import com.example.smartvolt.ui.components.admin.ItemMarcaAdmin
import com.example.smartvolt.ui.components.admin.PildoraAccionAdmin
import com.example.smartvolt.ui.components.admin.TarjetaNavegacionAdmin
import com.example.smartvolt.ui.components.calendario.CalendarioAsistenciaDialog
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.viewmodel.AdminAsistenciaViewModel
import java.util.Calendar

/**
 * Asistencia del día de la faena. Reutiliza el calendario del trabajador (CalendarioAsistenciaDialog).
 * Calendario y popup mensual se abren desde las píldoras bajo la tarjeta de faena.
 */
@Composable
fun AsistenciaAdminView(
    onVerTrabajador: (String) -> Unit,
    onVerFaenas: () -> Unit,
    onVerHorasExtra: () -> Unit,
    viewModel: AdminAsistenciaViewModel = viewModel()
) {
    val estado by viewModel.asistencia.collectAsState()
    val filtro by viewModel.filtro.collectAsState()
    val busqueda by viewModel.busqueda.collectAsState()
    val visibles by viewModel.trabajadoresVisibles.collectAsState()
    var mostrarCalendario by remember { mutableStateOf(false) }
    var mostrarMes by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.cargarAsistencia() }

    val datos: AsistenciaDia? = estado.datosOrNull()

    if (mostrarCalendario && datos != null) {
        val hoy = remember { Calendar.getInstance() }
        CalendarioAsistenciaDialog(
            onDismiss = { mostrarCalendario = false },
            estadoDia = { anio, mes, dia ->
                val mesActual = anio == hoy.get(Calendar.YEAR) && mes == hoy.get(Calendar.MONTH)
                when {
                    mesActual && dia == hoy.get(Calendar.DAY_OF_MONTH) -> EstadoDiaAsistencia.HOY
                    mesActual && dia in datos.diasConAsistencia -> EstadoDiaAsistencia.ASISTIDO
                    else -> null
                }
            }
        )
    }
    if (mostrarMes && datos != null) {
        DetalleAsistenciasAdminSheet(
            mes = FormatoAdmin.mes(),
            resumen = "${datos.totalAsistenciasMes} asistencias · ${datos.faena.nombre}",
            items = datos.asistenciasMes,
            nota = datos.notaDiasAnteriores,
            onDismiss = { mostrarMes = false }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(FondoPrincipal)) {
        EncabezadoPantallaAdmin(
            titulo = "Asistencia",
            icono = Icons.Filled.CalendarMonth,
            subtitulo = "Hoy · ${FormatoAdmin.fechaCorta()}" + (datos?.let { " · Turno ${it.turno}" } ?: "")
        )
        ContenidoConEstado(
            estado = estado,
            recurso = "asistencia",
            vacioTitulo = "No hay trabajadores en esta faena",
            vacioMensaje = "Los trabajadores asignados aparecerán aquí.",
            onReintentar = viewModel::cargarAsistencia,
            modifier = Modifier.weight(1f)
        ) { d ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    TarjetaNavegacionAdmin(Icons.Filled.Business, d.faena.nombre, d.faena.resumen, onVerFaenas)
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PildoraAccionAdmin("Calendario", Icons.Filled.CalendarMonth, { mostrarCalendario = true })
                        PildoraAccionAdmin("Mes", Icons.Outlined.ViewList, { mostrarMes = true })
                        PildoraAccionAdmin("Horas extra", Icons.Outlined.Schedule, onVerHorasExtra)
                    }
                }
                item {
                    FiltroPildorasAdmin(
                        opciones = FiltroAsistenciaAdmin.entries,
                        seleccionada = filtro,
                        etiqueta = { it.etiqueta },
                        onSeleccion = viewModel::cambiarFiltro
                    )
                }
                item {
                    CampoAdmin(
                        etiqueta = "Buscar por nombre",
                        valor = busqueda,
                        onValorChange = viewModel::cambiarBusqueda,
                        placeholder = "Buscar trabajador…"
                    )
                }
                if (visibles.isEmpty()) {
                    item { Text("Sin resultados para este filtro.", fontSize = 14.sp, color = TextoSecundario, modifier = Modifier.padding(8.dp)) }
                }
                items(visibles, key = { it.id }) { t ->
                    ItemMarcaAdmin(
                        titulo = t.nombre,
                        subtitulo = "${t.cargo} · ${t.faena}",
                        hora = t.hora,
                        estado = t.estado,
                        onClick = { onVerTrabajador(t.id) }
                    )
                }
            }
        }
    }
}
