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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material3.Text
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
import com.example.smartvolt.ui.components.admin.AlertaMensajeAdmin
import com.example.smartvolt.ui.components.admin.BotonAdmin
import com.example.smartvolt.ui.components.admin.CampoAdmin
import com.example.smartvolt.ui.components.admin.ContenidoConEstado
import com.example.smartvolt.ui.components.admin.EncabezadoPantallaAdmin
import com.example.smartvolt.ui.components.admin.EstiloBotonAdmin
import com.example.smartvolt.ui.components.admin.MapaEsquematicoCard
import com.example.smartvolt.ui.components.admin.SelectorAdmin
import com.example.smartvolt.ui.components.admin.TarjetaNavegacionAdmin
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.SuperficieSecundaria
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.viewmodel.AdminFaenasViewModel
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun FaenasAdminView(
    onNueva: () -> Unit,
    onEditar: (String) -> Unit,
    viewModel: AdminFaenasViewModel = viewModel()
) {
    val estado by viewModel.faenas.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()

    LaunchedEffect(Unit) { viewModel.cargar() }
    // Si la faena tiene trabajadores, el diálogo explica por qué no se puede desactivar
    AlertaMensajeAdmin(mensaje, viewModel::descartarMensaje)

    Column(modifier = Modifier.fillMaxSize().background(FondoPrincipal)) {
        EncabezadoPantallaAdmin("Faenas", icono = Icons.Filled.Business)
        ContenidoConEstado(
            estado = estado,
            recurso = "faenas",
            vacioTitulo = "No hay faenas registradas",
            vacioMensaje = "Crea una faena desde Gestión.",
            onReintentar = viewModel::cargar,
            modifier = Modifier.weight(1f),
            vacioAccion = { BotonAdmin("+ Nueva faena", onNueva) }
        ) { faenas ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { BotonAdmin("+ Nueva faena", onNueva, estilo = EstiloBotonAdmin.AZUL) }
                items(faenas, key = { it.id }) { f ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        TarjetaNavegacionAdmin(Icons.Filled.Business, f.nombre, f.resumen, onClick = { onEditar(f.id) })
                        Column(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                                .background(SuperficieSecundaria).padding(14.dp)
                        ) {
                            Text("Supervisor asignado", fontSize = 12.sp, color = TextoSecundario)
                            Text(f.supervisor, fontSize = 16.sp, color = TextoPrincipal)
                        }
                        MapaEsquematicoCard(radioMetros = f.radioMetros)
                        Text(
                            "${f.trabajadoresAsignados} trabajadores asignados · Radio de ${f.radioMetros} m",
                            fontSize = 15.sp, fontWeight = FontWeight.Medium, color = TextoPrincipal
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            BotonAdmin("Editar", { onEditar(f.id) }, Modifier.weight(1f), EstiloBotonAdmin.AZUL_SOLIDO)
                            BotonAdmin("Desactivar", { viewModel.desactivar(f.id) }, Modifier.weight(1f), EstiloBotonAdmin.CONTORNO_ROJO)
                        }
                    }
                }
            }
        }
    }
}

/** Formulario único para "Nueva faena" (idFaena == null) y "Editar faena". */
@Composable
fun FaenaFormAdminView(
    idFaena: String?,
    onVolver: () -> Unit,
    viewModel: AdminFaenasViewModel = viewModel()
) {
    val estado by viewModel.estadoFormulario.collectAsState()
    val form by viewModel.formulario.collectAsState()
    val errores by viewModel.errores.collectAsState()
    val supervisores by viewModel.supervisores.collectAsState()
    val guardando by viewModel.guardando.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    val edicion = idFaena != null

    LaunchedEffect(idFaena) { viewModel.prepararFormulario(idFaena) }
    AlertaMensajeAdmin(mensaje, viewModel::descartarMensaje)

    Column(modifier = Modifier.fillMaxSize().background(FondoPrincipal)) {
        EncabezadoPantallaAdmin(if (edicion) "Editar faena" else "Nueva faena", onVolver = onVolver)
        ContenidoConEstado(
            estado = estado,
            recurso = if (edicion) "editar faena" else "formulario",
            vacioTitulo = "No se encontró la faena",
            vacioMensaje = "Vuelve a la lista e inténtalo otra vez.",
            onReintentar = { viewModel.prepararFormulario(idFaena) },
            modifier = Modifier.weight(1f)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CampoAdmin("Nombre", form.nombre, { viewModel.actualizarFormulario(form.copy(nombre = it)) },
                    placeholder = "Nombre de la faena", error = errores.nombre)
                CampoAdmin("Dirección", form.direccion, { viewModel.actualizarFormulario(form.copy(direccion = it)) },
                    placeholder = "Dirección ficticia", error = errores.direccion)
                SelectorAdmin("Supervisor", form.supervisor, supervisores,
                    { viewModel.actualizarFormulario(form.copy(supervisor = it)) },
                    textoVacio = "Seleccionar supervisor", error = errores.supervisor)
                CampoAdmin("Radio del perímetro (m)", form.radio,
                    { viewModel.actualizarFormulario(form.copy(radio = it.filter { c -> c.isDigit() })) },
                    error = errores.radio, teclado = KeyboardType.Number)
                CampoAdmin("Latitud del centro", form.latitud,
                    { viewModel.actualizarFormulario(form.copy(latitud = it.filter { c -> c.isDigit() || c == '.' || c == '-' })) },
                    placeholder = "-33.4489", error = errores.latitud, teclado = KeyboardType.Decimal)
                CampoAdmin("Longitud del centro", form.longitud,
                    { viewModel.actualizarFormulario(form.copy(longitud = it.filter { c -> c.isDigit() || c == '.' || c == '-' })) },
                    placeholder = "-70.6693", error = errores.longitud, teclado = KeyboardType.Decimal)

                Text("Perímetro de referencia", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                MapaEsquematicoCard(radioMetros = form.radio.toIntOrNull() ?: 150)
                Text(
                    "Esquema ficticio · Radio de ${form.radio.ifEmpty { "—" }} m. No muestra ubicaciones reales de personas.",
                    fontSize = 14.sp, color = TextoSecundario
                )

                BotonAdmin("Guardar faena", { viewModel.guardar(onVolver) }, habilitado = !guardando)
                if (edicion) {
                    BotonAdmin("Desactivar faena", { viewModel.desactivarEnEdicion(onVolver) }, estilo = EstiloBotonAdmin.CONTORNO_ROJO)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
