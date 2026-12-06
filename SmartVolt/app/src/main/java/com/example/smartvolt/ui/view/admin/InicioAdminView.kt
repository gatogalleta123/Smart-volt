package com.example.smartvolt.ui.view.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvolt.model.domain.EstadoCarga
import com.example.smartvolt.model.domain.FormatoAdmin
import com.example.smartvolt.model.domain.ResumenInicioAdmin
import com.example.smartvolt.ui.components.admin.AvisoCardAdmin
import com.example.smartvolt.ui.components.admin.BotonAdmin
import com.example.smartvolt.ui.components.admin.ContenidoConEstado
import com.example.smartvolt.ui.components.admin.EncabezadoPantallaAdmin
import com.example.smartvolt.ui.components.admin.EstiloBotonAdmin
import com.example.smartvolt.ui.components.admin.ResumenFaenaCard
import com.example.smartvolt.ui.components.admin.TarjetaMetricaAdmin
import com.example.smartvolt.ui.theme.Advertencia
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.viewmodel.AdminInicioViewModel

@Composable
fun InicioAdminView(
    onVerSolicitudes: () -> Unit,
    onEnviarAviso: () -> Unit,
    onVerAsistencia: () -> Unit,
    viewModel: AdminInicioViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(FondoPrincipal)) {
        // En el estado normal el saludo hace de título; en los demás se muestra "Inicio"
        if (estado !is EstadoCarga.Exito) EncabezadoPantallaAdmin("Inicio", icono = Icons.Filled.Home)
        ContenidoConEstado(
            estado = estado,
            recurso = "inicio",
            vacioTitulo = "No hay resumen disponible",
            vacioMensaje = "El resumen aparecerá cuando se registre asistencia.",
            onReintentar = viewModel::cargar,
            modifier = Modifier.weight(1f)
        ) { resumen ->
            InicioContenido(resumen, onVerSolicitudes, onEnviarAviso, onVerAsistencia)
        }
    }
}

@Composable
private fun InicioContenido(
    r: ResumenInicioAdmin,
    onVerSolicitudes: () -> Unit,
    onEnviarAviso: () -> Unit,
    onVerAsistencia: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text("Hola ${r.nombreAdmin}!", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
            Text(FormatoAdmin.fechaLarga(), fontSize = 14.sp, color = TextoSecundario, modifier = Modifier.padding(top = 8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TarjetaMetricaAdmin(r.asistidosHoy, "Asistidos hoy", AzulCorporativo, Modifier.weight(1f))
            TarjetaMetricaAdmin(r.ausentes, "Ausentes", Error, Modifier.weight(1f))
            TarjetaMetricaAdmin(r.solicitudesPendientes, "Solicitudes pendientes", Advertencia, Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Avisos", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
            BotonAdmin("Enviar aviso", onEnviarAviso, Modifier.width(170.dp), EstiloBotonAdmin.AZUL_SOLIDO)
        }

        val aviso = r.ultimoAviso
        if (aviso != null) {
            AvisoCardAdmin("Último aviso enviado", aviso.mensaje, "${aviso.autor} · ${aviso.cuando}")
        } else {
            Text("Aún no has enviado avisos.", fontSize = 14.sp, color = TextoSecundario)
        }

        Text("Asistencia por faena", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
        ResumenFaenaCard(
            porcentaje = r.porcentaje,
            nombre = r.faenaNombre,
            detalle = "${r.presentes} presentes · ${r.sinEntrada} sin entrada"
        )
        BotonAdmin("Ver asistencia de hoy", onVerAsistencia, estilo = EstiloBotonAdmin.CONTORNO_AZUL)
        BotonAdmin(
            texto = when (r.solicitudesPendientes) {
                0 -> "Sin solicitudes pendientes"
                1 -> "1 solicitud pendiente  →"
                else -> "${r.solicitudesPendientes} solicitudes pendientes  →"
            },
            onClick = onVerSolicitudes,
            estilo = EstiloBotonAdmin.AZUL_SOLIDO
        )
    }
}
