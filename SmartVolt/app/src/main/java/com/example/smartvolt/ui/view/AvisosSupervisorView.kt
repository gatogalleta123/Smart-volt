package com.example.smartvolt.ui.view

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvolt.model.remote.dto.AvisoResponse
import com.example.smartvolt.model.remote.SesionAutenticada
import com.example.smartvolt.ui.components.admin.AvisoCardAdmin
import com.example.smartvolt.ui.components.admin.EncabezadoPantallaAdmin
import com.example.smartvolt.ui.components.encabezados.HeaderSupervisor
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.AzulRey
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.viewmodel.AvisosSupervisorViewModel
import com.example.smartvolt.viewmodel.fabricaViewModel

@Composable
fun AvisosSupervisorView(
    onMenuClick: () -> Unit,
    onEscanearQr: () -> Unit,
    viewModel: AvisosSupervisorViewModel = viewModel(
        factory = fabricaViewModel { AvisosSupervisorViewModel() }
    )
) {
    val estado by viewModel.estado.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(FondoPrincipal)) {
        Column(modifier = Modifier.fillMaxWidth().background(AzulRey)) {
            HeaderSupervisor(
                nombre = SesionAutenticada.actual?.nombre?.substringBefore(" ") ?: "Supervisor",
                onMenuClick = onMenuClick,
                onQrClick = onEscanearQr
            )
        }

        if (estado.formularioVisible) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EncabezadoPantallaAdmin("Crear aviso", onVolver = viewModel::cerrarFormulario)
                Text("El aviso será publicado para los trabajadores de tu faena.", color = TextoSecundario)
                OutlinedTextField(
                    value = estado.titulo,
                    onValueChange = viewModel::cambiarTitulo,
                    label = { Text("Título") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = estado.mensaje,
                    onValueChange = viewModel::cambiarMensaje,
                    label = { Text("Mensaje") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                estado.error?.let { Text(it, color = Error) }
                Button(
                    onClick = viewModel::enviar,
                    enabled = !estado.guardando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (estado.guardando) {
                        CircularProgressIndicator()
                    } else {
                        Text("Publicar aviso")
                    }
                }
                Button(
                    onClick = viewModel::cerrarFormulario,
                    enabled = !estado.guardando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancelar")
                }
            }
        } else {
            when {
                estado.cargando -> CircularProgressIndicator(
                    modifier = Modifier.padding(24.dp),
                    color = AzulCorporativo
                )
                estado.error != null -> Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(estado.error.orEmpty(), color = Error)
                    Button(onClick = viewModel::cargar) { Text("Reintentar") }
                }
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Avisos enviados",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextoPrincipal
                            )
                            Button(onClick = viewModel::abrirFormulario) {
                                Icon(Icons.Outlined.Campaign, contentDescription = null)
                                Text(" Crear")
                            }
                        }
                    }
                    estado.confirmacion?.let { mensaje ->
                        item { Text(mensaje, color = AzulCorporativo) }
                    }
                    if (estado.avisos.isEmpty()) {
                        item { Text("Aún no has publicado avisos.", color = TextoSecundario) }
                    }
                    items(estado.avisos, key = AvisoResponse::id) { aviso ->
                        AvisoCardAdmin(
                            titulo = aviso.titulo,
                            mensaje = aviso.mensaje,
                            meta = "${aviso.autorNombre} · ${aviso.creadoEn?.replace('T', ' ') ?: ""}"
                        )
                    }
                    item { Spacer(modifier = Modifier.height(8.dp)) }
                }
            }
        }
    }
}
