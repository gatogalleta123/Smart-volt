package com.example.smartvolt.ui.view.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvolt.model.domain.FiltroSolicitud
import com.example.smartvolt.model.domain.SolicitudCorreccion
import com.example.smartvolt.model.domain.ValidacionesAdmin
import com.example.smartvolt.ui.components.admin.AlertaMensajeAdmin
import com.example.smartvolt.ui.components.admin.CampoAdmin
import com.example.smartvolt.ui.components.admin.ContenidoConEstado
import com.example.smartvolt.ui.components.admin.DialogoAdmin
import com.example.smartvolt.ui.components.admin.EncabezadoPantallaAdmin
import com.example.smartvolt.ui.components.admin.FiltroPildorasAdmin
import com.example.smartvolt.ui.components.admin.SolicitudCardAdmin
import com.example.smartvolt.ui.components.admin.TarjetaVacioAdmin
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.viewmodel.AdminSolicitudesViewModel

/** Solicitudes de corrección con filtros y diálogos de confirmación / motivo de rechazo. */
@Composable
fun SolicitudesAdminView(viewModel: AdminSolicitudesViewModel = viewModel()) {
    val estado by viewModel.estado.collectAsState()
    val filtro by viewModel.filtro.collectAsState()
    val visibles by viewModel.visibles.collectAsState()
    val pendientes by viewModel.pendientes.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()

    var porAprobar by remember { mutableStateOf<SolicitudCorreccion?>(null) }
    var porRechazar by remember { mutableStateOf<SolicitudCorreccion?>(null) }
    var motivo by remember { mutableStateOf("") }
    var errorMotivo by remember { mutableStateOf<String?>(null) }

    porAprobar?.let { s ->
        DialogoAdmin(
            icono = Icons.Outlined.VerifiedUser,
            titulo = "Confirmar aprobación",
            mensaje = "Se generará una marca de corrección marcada como manual. Esta acción no se puede deshacer.",
            textoPrimario = "Confirmar veredicto",
            onPrimario = { viewModel.aprobar(s.id); porAprobar = null },
            onCerrar = { porAprobar = null },
            textoSecundario = "Cancelar"
        )
    }

    porRechazar?.let { s ->
        DialogoAdmin(
            icono = Icons.Outlined.Warning,
            titulo = "Rechazar solicitud",
            mensaje = "Explica el motivo del rechazo. La marca original se conservará sin cambios.",
            textoPrimario = "Confirmar rechazo",
            onPrimario = {
                // Validación en ValidacionesAdmin (fuera de la UI)
                errorMotivo = ValidacionesAdmin.validarMotivoRechazo(motivo)
                if (errorMotivo == null) {
                    viewModel.rechazar(s.id, motivo)
                    porRechazar = null
                }
            },
            onCerrar = { porRechazar = null },
            textoSecundario = "Cancelar",
            contenido = {
                CampoAdmin(
                    etiqueta = "Motivo del rechazo *",
                    valor = motivo,
                    onValorChange = { motivo = it; if (errorMotivo != null) errorMotivo = ValidacionesAdmin.validarMotivoRechazo(it) },
                    error = errorMotivo,
                    lineas = 3
                )
            }
        )
    }

    AlertaMensajeAdmin(mensaje, viewModel::descartarMensaje)

    val subtitulo = when (filtro) {
        FiltroSolicitud.PENDIENTES -> "Correcciones de asistencia · $pendientes pendientes"
        FiltroSolicitud.APROBADAS -> "Solicitudes aprobadas · Historial de veredictos"
        FiltroSolicitud.RECHAZADAS -> "Solicitudes rechazadas · Historial de veredictos"
        FiltroSolicitud.TODAS -> "Todas las solicitudes · Historial de veredictos"
    }

    Column(modifier = Modifier.fillMaxSize().background(FondoPrincipal)) {
        EncabezadoPantallaAdmin("Solicitudes", icono = Icons.AutoMirrored.Filled.Assignment, subtitulo = subtitulo)
        ContenidoConEstado(
            estado = estado,
            recurso = "solicitudes",
            vacioTitulo = "No hay solicitudes",
            vacioMensaje = "Las nuevas solicitudes aparecerán aquí.",
            onReintentar = { viewModel.cargar() },
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    FiltroPildorasAdmin(
                        opciones = FiltroSolicitud.entries,
                        seleccionada = filtro,
                        etiqueta = { it.etiqueta },
                        onSeleccion = viewModel::cambiarFiltro
                    )
                }
                if (visibles.isEmpty()) {
                    item {
                        val (titulo, texto) = when (filtro) {
                            FiltroSolicitud.PENDIENTES -> "No hay solicitudes pendientes" to "Las nuevas solicitudes aparecerán aquí."
                            FiltroSolicitud.APROBADAS -> "No hay solicitudes aprobadas" to "Los veredictos aprobados aparecerán aquí."
                            FiltroSolicitud.RECHAZADAS -> "No hay solicitudes rechazadas" to "Los veredictos rechazados aparecerán aquí."
                            FiltroSolicitud.TODAS -> "No hay solicitudes" to "Las nuevas solicitudes aparecerán aquí."
                        }
                        TarjetaVacioAdmin(titulo, texto)
                    }
                }
                items(visibles, key = { it.id }) { s ->
                    SolicitudCardAdmin(
                        solicitud = s,
                        onAprobar = { porAprobar = s },
                        onRechazar = { motivo = ""; errorMotivo = null; porRechazar = s }
                    )
                }
            }
        }
    }
}
