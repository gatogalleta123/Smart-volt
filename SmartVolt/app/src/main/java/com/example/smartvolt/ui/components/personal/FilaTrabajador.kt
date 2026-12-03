package com.example.smartvolt.ui.components.personal

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import com.example.smartvolt.ui.components.asistencia.BadgeEstado
import com.example.smartvolt.ui.components.perfil.AvatarTrabajador
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Borde
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.SuperficieSecundaria
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.ui.theme.TextoSobreAzul

/** Tarjeta de un trabajador: avatar, nombre, subtítulo y un [acciones] a la derecha. */
@Composable
fun FilaTrabajador(
    nombre: String,
    subtitulo: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    acciones: @Composable () -> Unit = {}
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
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarTrabajador()
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nombre,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
                Text(text = subtitulo, fontSize = 14.sp, color = TextoSecundario)
            }
            acciones()
        }
    }
}

/** Badge de estado + flecha (listas de Personal y Asistencia). */
@Composable
fun AccionesEstadoTrabajador(estado: EstadoVisibleTrabajador) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        BadgeEstado(
            texto = estado.etiqueta,
            fondo = SuperficieSecundaria,
            colorTexto = estado.color,
            tamanoTexto = 13.sp
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Ver detalle",
            tint = TextoSecundario,
            modifier = Modifier.size(24.dp)
        )
    }
}

/** Badge azul con la hora (lista "Usuarios registrados" de Inicio). */
@Composable
fun BadgeHora(hora: String) {
    BadgeEstado(
        texto = hora,
        fondo = AzulCorporativo,
        colorTexto = TextoSobreAzul,
        tamanoTexto = 13.sp
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFEDF3FA)
@Composable
fun FilaTrabajadorPreview() {
    SmartVoltTheme(dynamicColor = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FilaTrabajador("Juan Pérez", "Operario") { BadgeHora("09:00") }
            FilaTrabajador("Carlos López", "Albañil · Entrada 09:15") {
                AccionesEstadoTrabajador(EstadoVisibleTrabajador.PENDIENTE)
            }
            FilaTrabajador("Ana Torres", "Electricista · Sin entrada") {
                AccionesEstadoTrabajador(EstadoVisibleTrabajador.FALTANTE)
            }
        }
    }
}