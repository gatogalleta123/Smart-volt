package com.example.smartvolt.ui.view.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvolt.model.domain.EstadoMarcaAdmin
import com.example.smartvolt.ui.components.admin.ChipAdmin
import com.example.smartvolt.ui.components.admin.ContenidoConEstado
import com.example.smartvolt.ui.components.admin.EncabezadoPantallaAdmin
import com.example.smartvolt.ui.components.admin.ItemMarcaAdmin
import com.example.smartvolt.ui.components.admin.LineaAuditoriaAdmin
import com.example.smartvolt.ui.components.admin.MapaEsquematicoCard
import com.example.smartvolt.ui.components.admin.TarjetaNavegacionAdmin
import com.example.smartvolt.ui.components.encabezados.TituloSeccion
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.FondoError
import com.example.smartvolt.ui.theme.FondoInformacion
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.SuperficieSecundaria
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.viewmodel.AdminAsistenciaViewModel

/** Detalle del trabajador: resumen de jornada + historial de marcas del día. */
@Composable
fun DetalleTrabajadorAdminView(
    idTrabajador: String,
    onVolver: () -> Unit,
    onVerMarca: (String) -> Unit,
    onVerHistorial: (String) -> Unit,
    viewModel: AdminAsistenciaViewModel = viewModel()
) {
    val estado by viewModel.detalle.collectAsState()
    LaunchedEffect(idTrabajador) { viewModel.cargarDetalle(idTrabajador) }

    Column(modifier = Modifier.fillMaxSize().background(FondoPrincipal)) {
        EncabezadoPantallaAdmin("Detalle del trabajador", onVolver = onVolver)
        ContenidoConEstado(
            estado = estado,
            recurso = "detalle del trabajador",
            vacioTitulo = "No hay marcas para esta jornada",
            vacioMensaje = "Las marcas registradas aparecerán aquí.",
            onReintentar = { viewModel.cargarDetalle(idTrabajador) },
            modifier = Modifier.weight(1f)
        ) { d ->
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column {
                    Text(d.nombre, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                    Text("${d.cargo} · ID ${d.codigo} · ${d.faena}", fontSize = 14.sp, color = TextoSecundario)
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Superficie),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Resumen de jornada", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                        d.resumen.forEach { fila ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(fila.etiqueta, fontSize = 14.sp, color = TextoSecundario)
                                Text(fila.valor, fontSize = 15.sp, color = TextoPrincipal)
                            }
                        }
                    }
                }
                TituloSeccion(texto = "Historial de marcas", icono = Icons.Outlined.Schedule)
                d.marcas.forEach { m ->
                    ItemMarcaAdmin(m.titulo, "${m.fecha} · ${m.faena}", m.hora, m.estado, onClick = { onVerMarca(m.id) })
                }
                if (d.registroManual != null) {
                    ChipAdmin("Manual", FondoInformacion, AzulCorporativo)
                    LineaAuditoriaAdmin(d.registroManual)
                }
                TextButton(onClick = { onVerHistorial(d.id) }) {
                    Text("Ver auditoría de correcciones", color = AzulCorporativo)
                }
            }
        }
    }
}

/** Historial de marcas con correcciones (la marca original nunca se borra: la anulación es otro registro). */
@Composable
fun HistorialMarcasAdminView(
    idTrabajador: String,
    viewModel: AdminAsistenciaViewModel = viewModel()
) {
    val estado by viewModel.historial.collectAsState()
    LaunchedEffect(idTrabajador) { viewModel.cargarHistorial(idTrabajador) }

    Column(modifier = Modifier.fillMaxSize().background(FondoPrincipal)) {
        EncabezadoPantallaAdmin("Historial de marcas", icono = Icons.Filled.CalendarMonth)
        ContenidoConEstado(
            estado = estado,
            recurso = "historial de marcas",
            vacioTitulo = "No hay registros de auditoría",
            vacioMensaje = "Las correcciones registradas aparecerán aquí.",
            onReintentar = { viewModel.cargarHistorial(idTrabajador) },
            modifier = Modifier.weight(1f)
        ) { h ->
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(h.trabajador, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                    Text("${h.cargo} · ${h.faena}", fontSize = 14.sp, color = TextoSecundario)
                }
                h.marcas.forEach { m ->
                    ItemMarcaAdmin(m.titulo, "${m.fecha} · ${m.faena}", m.hora, m.estado)
                }
                if (h.marcas.any { it.estado == EstadoMarcaAdmin.ANULADA }) {
                    ChipAdmin("Anulada", FondoError, Error)
                }
                if (h.anulacion != null) LineaAuditoriaAdmin(h.anulacion)
                if (h.motivo != null) {
                    Column(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                            .background(SuperficieSecundaria).padding(14.dp)
                    ) {
                        Text("Motivo de la corrección", fontSize = 12.sp, color = TextoSecundario)
                        Text(h.motivo, fontSize = 15.sp, color = TextoPrincipal)
                    }
                }
                Text(
                    "La anulación es un nuevo registro de auditoría. No se elimina ni se edita la marca original.",
                    fontSize = 14.sp, color = TextoSecundario
                )
            }
        }
    }
}

/** Ubicación de una marca sobre un mapa esquemático (sin ubicaciones reales de personas). */
@Composable
fun UbicacionMarcaAdminView(
    idMarca: String,
    onVerFaenas: () -> Unit,
    viewModel: AdminAsistenciaViewModel = viewModel()
) {
    val estado by viewModel.ubicacion.collectAsState()
    LaunchedEffect(idMarca) { viewModel.cargarUbicacion(idMarca) }

    Column(modifier = Modifier.fillMaxSize().background(FondoPrincipal)) {
        EncabezadoPantallaAdmin("Ubicación de la marca", icono = Icons.Filled.CalendarMonth)
        ContenidoConEstado(
            estado = estado,
            recurso = "ubicación de la marca",
            vacioTitulo = "Sin ubicación disponible",
            vacioMensaje = "Esta marca no cuenta con una ubicación registrada.",
            onReintentar = { viewModel.cargarUbicacion(idMarca) },
            modifier = Modifier.weight(1f)
        ) { u ->
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(u.titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                TarjetaNavegacionAdmin(Icons.Filled.Business, u.faena.nombre, u.faena.resumen, onVerFaenas)
                MapaEsquematicoCard(radioMetros = u.faena.radioMetros)
                Text(
                    "Ubicación de referencia ficticia. No representa ubicaciones reales de personas.",
                    fontSize = 14.sp, color = TextoSecundario
                )
                LineaAuditoriaAdmin(u.registro)
            }
        }
    }
}
