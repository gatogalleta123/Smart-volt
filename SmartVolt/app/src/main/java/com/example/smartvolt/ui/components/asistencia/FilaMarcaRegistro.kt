package com.example.smartvolt.ui.components.asistencia

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.model.domain.EstadoMarca
import com.example.smartvolt.ui.theme.Advertencia
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Borde
import com.example.smartvolt.ui.theme.Exito
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.SuperficieSecundaria
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario

/** Etiqueta de una marca en las vistas del supervisor. */
fun EstadoMarca.etiquetaSupervisor(): String = when (this) {
    EstadoMarca.VALIDADA -> "Validada"
    EstadoMarca.PENDIENTE -> "Por revisar"
}

/** Color del texto del badge para cada estado. */
fun EstadoMarca.colorSupervisor(): Color = when (this) {
    EstadoMarca.VALIDADA -> Exito
    EstadoMarca.PENDIENTE -> Advertencia
}

/** Tarjeta de una marca: ícono de estado, título, detalle y badge. */
@Composable
fun FilaMarcaRegistro(
    titulo: String,
    detalle: String,
    estado: EstadoMarca,
    modifier: Modifier = Modifier,
    mostrarIcono: Boolean = true
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Borde, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (mostrarIcono) {
                IconoEstadoMarca(estado)
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextoPrincipal
                )
                Text(text = detalle, fontSize = 14.sp, color = TextoSecundario)
            }
            BadgeEstado(
                texto = estado.etiquetaSupervisor(),
                fondo = SuperficieSecundaria,
                colorTexto = estado.colorSupervisor(),
                tamanoTexto = 13.sp
            )
        }
    }
}

@Composable
private fun IconoEstadoMarca(estado: EstadoMarca) {
    when (estado) {
        EstadoMarca.VALIDADA -> Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = "Validada",
            tint = AzulCorporativo,
            modifier = Modifier.size(24.dp)
        )
        EstadoMarca.PENDIENTE -> Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(Advertencia),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.PriorityHigh,
                contentDescription = "Por revisar",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFEDF3FA)
@Composable
fun FilaMarcaRegistroPreview() {
    SmartVoltTheme(dynamicColor = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FilaMarcaRegistro("Marca de entrada", "Hoy · 3 dic · 09:00", EstadoMarca.VALIDADA)
            FilaMarcaRegistro("Marca de entrada", "Hoy · 3 dic · 09:15", EstadoMarca.PENDIENTE)
        }
    }
}