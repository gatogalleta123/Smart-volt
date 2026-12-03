package com.example.smartvolt.ui.components.incidencias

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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.model.domain.Incidencia
import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import com.example.smartvolt.ui.components.asistencia.BadgeEstado
import com.example.smartvolt.ui.theme.Advertencia
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Borde
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.SuperficieSecundaria
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.ui.util.fechaCorta

/** Tarjeta de una marca por revisar (lista de Revisiones pendientes). */
@Composable
fun TarjetaIncidencia(
    incidencia: Incidencia,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Borde, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = incidencia.trabajadorNombre,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoPrincipal,
                    modifier = Modifier.weight(1f)
                )
                BadgePendiente()
            }
            Text(text = incidencia.trabajadorCargo, fontSize = 14.sp, color = TextoSecundario)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoAlerta()
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = incidencia.tipo.titulo, fontSize = 15.sp, color = TextoPrincipal)
            }
            Text(
                text = "${fechaCorta(incidencia.fechaIso)} · ${incidencia.hora} · ${incidencia.faena}",
                fontSize = 13.sp,
                color = TextoSecundario
            )
        }
    }
}

/** Badge amarillo "Pendiente". */
@Composable
fun BadgePendiente(modifier: Modifier = Modifier) {
    BadgeEstado(
        texto = "Pendiente",
        fondo = SuperficieSecundaria,
        colorTexto = Advertencia,
        tamanoTexto = 13.sp,
        modifier = modifier
    )
}

/** Círculo azul con "!" para alertas de revisión. */
@Composable
fun IconoAlerta(modifier: Modifier = Modifier, tamano: Dp = 22.dp) {
    Box(
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .background(AzulCorporativo),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.PriorityHigh,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(tamano * 0.65f)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFEDF3FA)
@Composable
fun TarjetaIncidenciaPreview() {
    SmartVoltTheme(dynamicColor = false) {
        TarjetaIncidencia(
            incidencia = DatosMockSupervisor.incidencias.first(),
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}