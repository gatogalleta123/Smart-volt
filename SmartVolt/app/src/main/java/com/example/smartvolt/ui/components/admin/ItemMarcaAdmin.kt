package com.example.smartvolt.ui.components.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.R
import com.example.smartvolt.model.domain.EstadoMarcaAdmin
import com.example.smartvolt.ui.theme.Advertencia
import com.example.smartvolt.ui.theme.AmarilloPrincipal
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.Exito
import com.example.smartvolt.ui.theme.FondoError
import com.example.smartvolt.ui.theme.FondoInformacion
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario

/**
 * Fila de marca/asistencia del administrador. Se reutiliza en: lista de asistencia, detalle del trabajador,
 * historial, horas extra, solicitudes y popup mensual.
 * El rayo usa el mismo sistema que MarcaAsistenciaCard (R.drawable.bolt_vector teñido según el estado),
 * pero el resto del componente es liviano (fondo celeste suave) para no enfatizar de más.
 */
@Composable
fun ItemMarcaAdmin(
    titulo: String,
    subtitulo: String,
    hora: String?,
    estado: EstadoMarcaAdmin,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val anulada = estado == EstadoMarcaAdmin.ANULADA
    val fondo = when (estado) {
        EstadoMarcaAdmin.SIN_ENTRADA -> FondoError
        EstadoMarcaAdmin.ANULADA -> Color.Transparent
        else -> FondoInformacion
    }
    // Mismo criterio que el trabajador: rayo amarillo si está validada, gris en los demás casos
    val colorRayo = if (estado == EstadoMarcaAdmin.VALIDADA || estado == EstadoMarcaAdmin.MANUAL) {
        AmarilloPrincipal
    } else {
        Color.Gray.copy(alpha = 0.7f)
    }
    val colorEstado = when (estado) {
        EstadoMarcaAdmin.VALIDADA, EstadoMarcaAdmin.MANUAL -> Exito
        EstadoMarcaAdmin.PENDIENTE -> Advertencia
        else -> Error
    }
    val tachado = if (anulada) TextDecoration.LineThrough else TextDecoration.None

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(fondo)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = R.drawable.bolt_vector),
            contentDescription = "Estado de la marca",
            tint = colorRayo,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titulo, fontSize = 16.sp, color = if (anulada) TextoSecundario else TextoPrincipal,
                textDecoration = tachado
            )
            Text(text = subtitulo, fontSize = 13.sp, color = TextoSecundario, textDecoration = tachado)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = hora ?: "—", fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = AzulCorporativo, textDecoration = tachado
            )
            Text(
                text = "${estado.simbolo} ${estado.etiqueta}", fontSize = 13.sp,
                fontWeight = FontWeight.Bold, color = colorEstado
            )
        }
    }
}
