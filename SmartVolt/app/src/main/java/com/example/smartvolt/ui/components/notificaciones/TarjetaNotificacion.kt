package com.example.smartvolt.ui.components.notificaciones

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.model.domain.CategoriaNotificacion
import com.example.smartvolt.model.domain.Notificacion
import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import com.example.smartvolt.ui.components.incidencias.IconoAlerta
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Borde
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario

/** Tarjeta de una notificación: ícono por categoría, título, detalle, fecha y estado (Nueva / Leída). */
@Composable
fun TarjetaNotificacion(
    notificacion: Notificacion,
    etiquetaFecha: String,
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            IconoNotificacion(notificacion.categoria)
            Spacer(modifier = Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = notificacion.titulo,
                    fontSize = 17.sp,
                    fontWeight = if (notificacion.leida) FontWeight.Normal else FontWeight.Medium,
                    color = TextoPrincipal
                )
                Text(text = notificacion.descripcion, fontSize = 14.sp, color = TextoSecundario)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = etiquetaFecha, fontSize = 13.sp, color = TextoSecundario)
                    if (notificacion.leida) {
                        Text(text = "Leída", fontSize = 13.sp, color = TextoSecundario)
                    } else {
                        Text(
                            text = "● Nueva",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AzulCorporativo
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IconoNotificacion(categoria: CategoriaNotificacion) {
    Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
        when (categoria) {
            CategoriaNotificacion.ASISTENCIA -> Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "Asistencia",
                tint = AzulCorporativo,
                modifier = Modifier.size(24.dp)
            )
            CategoriaNotificacion.INCIDENCIAS -> IconoAlerta(tamano = 22.dp)
            CategoriaNotificacion.SISTEMA -> Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = "Sistema",
                tint = AzulCorporativo,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFEDF3FA)
@Composable
fun TarjetaNotificacionPreview() {
    SmartVoltTheme(dynamicColor = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val lista = DatosMockSupervisor.notificaciones
            TarjetaNotificacion(lista[0], "Hoy · ${lista[0].hora}", onClick = {})
            TarjetaNotificacion(lista[1], "Hoy · ${lista[1].hora}", onClick = {})
            TarjetaNotificacion(lista[4], "Ayer · ${lista[4].hora}", onClick = {})
        }
    }
}