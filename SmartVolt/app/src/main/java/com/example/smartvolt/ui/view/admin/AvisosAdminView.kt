package com.example.smartvolt.ui.view.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Campaign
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
import com.example.smartvolt.model.domain.FormatoAdmin
import com.example.smartvolt.ui.components.admin.AlertaMensajeAdmin
import com.example.smartvolt.ui.components.admin.AvisoCardAdmin
import com.example.smartvolt.ui.components.admin.BotonAdmin
import com.example.smartvolt.ui.components.admin.CampoAdmin
import com.example.smartvolt.ui.components.admin.ContenidoConEstado
import com.example.smartvolt.ui.components.admin.DialogoAdmin
import com.example.smartvolt.ui.components.admin.EncabezadoPantallaAdmin
import com.example.smartvolt.ui.components.admin.EstiloBotonAdmin
import com.example.smartvolt.ui.components.admin.SelectorAdmin
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.viewmodel.AdminAvisosViewModel

@Composable
fun AvisosAdminView(onEnviar: () -> Unit, viewModel: AdminAvisosViewModel = viewModel()) {
    val estado by viewModel.avisos.collectAsState()
    LaunchedEffect(Unit) { viewModel.cargar() }

    Column(modifier = Modifier.fillMaxSize().background(FondoPrincipal)) {
        EncabezadoPantallaAdmin("Avisos enviados", icono = Icons.Outlined.Campaign)
        ContenidoConEstado(
            estado = estado,
            recurso = "avisos enviados",
            vacioTitulo = "Aún no has enviado avisos",
            vacioMensaje = "Los avisos enviados aparecerán aquí.",
            onReintentar = viewModel::cargar,
            modifier = Modifier.weight(1f),
            vacioAccion = { BotonAdmin("Enviar aviso", onEnviar, estilo = EstiloBotonAdmin.AMARILLO) }
        ) { avisos ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { BotonAdmin("Enviar aviso", onEnviar, estilo = EstiloBotonAdmin.AMARILLO) }
                item { Text(FormatoAdmin.fechaDeLaEn(), fontSize = 14.sp, color = TextoSecundario) }
                items(avisos, key = { it.id }) { a ->
                    AvisoCardAdmin(a.titulo, a.mensaje, "${a.autor} · ${a.cuando}")
                }
            }
        }
    }
}

@Composable
fun EnviarAvisoAdminView(onVolver: () -> Unit, viewModel: AdminAvisosViewModel = viewModel()) {
    val form by viewModel.formulario.collectAsState()
    val errores by viewModel.errores.collectAsState()
    val destinatarios by viewModel.destinatarios.collectAsState()
    val guardando by viewModel.guardando.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    var enviado by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.prepararFormulario() }
    AlertaMensajeAdmin(mensaje, viewModel::descartarMensaje)

    if (enviado) {
        DialogoAdmin(
            icono = Icons.Filled.Check,
            titulo = "Aviso enviado",
            mensaje = "El equipo de ${form.destinatario.ifEmpty { "la faena" }} podrá consultar tu aviso en Inicio.",
            textoPrimario = "Entendido",
            onPrimario = { enviado = false; onVolver() },
            onCerrar = { enviado = false; onVolver() }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(FondoPrincipal)) {
        EncabezadoPantallaAdmin("Enviar aviso", onVolver = onVolver)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SelectorAdmin("Destinatarios", form.destinatario, destinatarios,
                { viewModel.actualizarFormulario(form.copy(destinatario = it)) },
                textoVacio = "Seleccionar faena", error = errores.destinatario)
            CampoAdmin("Título", form.titulo, { viewModel.actualizarFormulario(form.copy(titulo = it)) },
                placeholder = "Coordinación de jornada", error = errores.titulo)
            CampoAdmin("Mensaje", form.mensaje, { viewModel.actualizarFormulario(form.copy(mensaje = it)) },
                placeholder = "Escribe el mensaje para el equipo", error = errores.mensaje, lineas = 3)
            Text("El aviso será visible para el equipo de la faena.", fontSize = 14.sp, color = TextoSecundario)
            BotonAdmin("Enviar aviso", { viewModel.enviar { enviado = true } }, habilitado = !guardando)
            BotonAdmin("Cancelar", onVolver, estilo = EstiloBotonAdmin.AZUL_SOLIDO)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
