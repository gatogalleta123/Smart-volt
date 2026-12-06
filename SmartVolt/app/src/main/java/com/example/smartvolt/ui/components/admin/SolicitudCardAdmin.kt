package com.example.smartvolt.ui.components.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.model.domain.EstadoSolicitud
import com.example.smartvolt.model.domain.EstadoMarcaAdmin
import com.example.smartvolt.model.domain.SolicitudCorreccion
import com.example.smartvolt.ui.theme.Advertencia
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.Exito
import com.example.smartvolt.ui.theme.FondoError
import com.example.smartvolt.ui.theme.FondoInformacion
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario

/** Tarjeta de solicitud de corrección. Pendiente: botones Aprobar/Rechazar. Resuelta: veredicto debajo. */
@Composable
fun SolicitudCardAdmin(
    solicitud: SolicitudCorreccion,
    onAprobar: () -> Unit,
    onRechazar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandida by remember { mutableStateOf(false) }
    val colorEstado = when (solicitud.estado) {
        EstadoSolicitud.PENDIENTE -> Advertencia
        EstadoSolicitud.APROBADA -> Exito
        EstadoSolicitud.RECHAZADA -> Error
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Superficie),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(solicitud.tipo.etiqueta, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AzulCorporativo)
                    Text(solicitud.estado.etiqueta, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colorEstado)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(solicitud.trabajador, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                Text("${solicitud.cargo} · ${solicitud.faena}", fontSize = 14.sp, color = TextoSecundario)
                Spacer(modifier = Modifier.height(12.dp))

                ItemMarcaAdmin(
                    titulo = solicitud.marca?.titulo ?: "Marca no asociada",
                    subtitulo = solicitud.marca?.let { "${it.fecha} · ${it.faena}" } ?: solicitud.faena,
                    hora = solicitud.marca?.hora,
                    estado = solicitud.marca?.estado ?: EstadoMarcaAdmin.SIN_REGISTRAR
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = solicitud.descripcion, fontSize = 15.sp, color = TextoPrincipal,
                    maxLines = if (expandida) Int.MAX_VALUE else 2, overflow = TextOverflow.Ellipsis
                )
                if (solicitud.descripcion.length > 80) {
                    Text(
                        text = if (expandida) "Ver menos" else "Ver más",
                        fontSize = 14.sp, color = AzulCorporativo,
                        modifier = Modifier.padding(top = 6.dp).clickable { expandida = !expandida }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LineaAuditoriaAdmin("Solicitado por ${solicitud.solicitadoPor}")

                if (solicitud.estado == EstadoSolicitud.PENDIENTE) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BotonAdmin("Aprobar", onAprobar, Modifier.weight(1f), EstiloBotonAdmin.VERDE)
                        BotonAdmin("Rechazar", onRechazar, Modifier.weight(1f), EstiloBotonAdmin.ROJO)
                    }
                }
            }
        }

        // Veredicto (fuera de la tarjeta, como en el mockup)
        if (solicitud.estado == EstadoSolicitud.APROBADA) {
            Spacer(modifier = Modifier.height(10.dp))
            ChipAdmin("Manual", FondoInformacion, AzulCorporativo)
        }
        if (solicitud.estado == EstadoSolicitud.RECHAZADA && solicitud.motivoRechazo != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(FondoError).padding(14.dp)
            ) {
                Text("Motivo del rechazo", fontSize = 12.sp, color = Error)
                Text(solicitud.motivoRechazo, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Error)
            }
        }
        if (solicitud.estado != EstadoSolicitud.PENDIENTE && solicitud.resolucion != null) {
            Spacer(modifier = Modifier.height(10.dp))
            LineaAuditoriaAdmin(solicitud.resolucion, Modifier.padding(horizontal = 4.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "La marca original se conserva. El veredicto queda registrado con autor y fecha.",
                fontSize = 14.sp, color = TextoSecundario, modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

/** Escudo + texto gris ("Solicitado por ...", "Aprobado por ..."). */
@Composable
fun LineaAuditoriaAdmin(texto: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = TextoSecundario, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(texto, fontSize = 13.sp, color = TextoSecundario)
    }
}

/** Etiqueta pequeña redondeada ("Manual", "Anulada"). */
@Composable
fun ChipAdmin(texto: String, fondo: androidx.compose.ui.graphics.Color, colorTexto: androidx.compose.ui.graphics.Color) {
    Text(
        text = texto, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colorTexto,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(fondo).padding(horizontal = 14.dp, vertical = 7.dp)
    )
}
