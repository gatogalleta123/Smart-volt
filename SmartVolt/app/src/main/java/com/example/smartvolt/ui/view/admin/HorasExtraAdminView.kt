package com.example.smartvolt.ui.view.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvolt.ui.components.admin.BotonAdmin
import com.example.smartvolt.ui.components.admin.ContenidoConEstado
import com.example.smartvolt.ui.components.admin.EncabezadoPantallaAdmin
import com.example.smartvolt.ui.components.admin.EstiloBotonAdmin
import com.example.smartvolt.ui.components.admin.ItemMarcaAdmin
import com.example.smartvolt.ui.components.admin.TarjetaNavegacionAdmin
import com.example.smartvolt.ui.components.admin.TarjetaResumenOscuraAdmin
import com.example.smartvolt.ui.components.asistencia.BadgeEstado
import com.example.smartvolt.ui.theme.Advertencia
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Exito
import com.example.smartvolt.ui.theme.FondoAdvertencia
import com.example.smartvolt.ui.theme.FondoExito
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.viewmodel.AdminAsistenciaViewModel

@Composable
fun HorasExtraAdminView(
    onVerFaenas: () -> Unit,
    viewModel: AdminAsistenciaViewModel = viewModel()
) {
    val estado by viewModel.horasExtra.collectAsState()
    LaunchedEffect(Unit) { viewModel.cargarHorasExtra() }

    Column(modifier = Modifier.fillMaxSize().background(FondoPrincipal)) {
        EncabezadoPantallaAdmin("Horas extra", icono = Icons.Outlined.Schedule)
        ContenidoConEstado(
            estado = estado,
            recurso = "horas extra",
            vacioTitulo = "No hay horas extra este mes",
            vacioMensaje = "Las jornadas adicionales aparecerán aquí.",
            onReintentar = viewModel::cargarHorasExtra,
            modifier = Modifier.weight(1f),
            vacioAccion = {
                BotonAdmin("Cambiar periodo", viewModel::cambiarPeriodo, estilo = EstiloBotonAdmin.AZUL)
            }
        ) { r ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { TarjetaNavegacionAdmin(Icons.Filled.Business, r.faena.nombre, r.faena.resumen, onVerFaenas) }
                item {
                    TarjetaResumenOscuraAdmin(
                        titulo = "Horas extra · ${r.periodo}",
                        valor = "${r.totalHoras} h",
                        lineaInferior = "${r.jornadas.size} jornadas · ${r.aprobadas} aprobadas · ${r.pendientes} pendientes",
                        textoBoton = "Cambiar periodo",
                        onBoton = viewModel::cambiarPeriodo
                    )
                }
                items(r.jornadas, key = { it.id }) { j ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Superficie),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Schedule, null, tint = AzulCorporativo, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    j.trabajador, fontSize = 17.sp, fontWeight = FontWeight.Medium,
                                    color = TextoPrincipal, modifier = Modifier.weight(1f)
                                )
                                BadgeEstado(
                                    texto = if (j.aprobada) "Aprobada" else "Pendiente",
                                    fondo = if (j.aprobada) FondoExito else FondoAdvertencia,
                                    colorTexto = if (j.aprobada) Exito else Advertencia
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(j.resumen, fontSize = 14.sp, color = TextoSecundario)
                            Spacer(modifier = Modifier.height(10.dp))
                            ItemMarcaAdmin(j.marca.titulo, "${j.marca.fecha} · ${j.marca.faena}", j.marca.hora, j.marca.estado)
                        }
                    }
                }
            }
        }
    }
}
