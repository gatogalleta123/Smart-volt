package com.example.smartvolt.ui.components.personal

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.model.domain.ResumenAsistencia
import com.example.smartvolt.ui.components.asistencia.BadgeEstado
import com.example.smartvolt.ui.components.contadores.ContadorInterno
import com.example.smartvolt.ui.components.contadores.FilaContadores
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Borde
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSobreAzul

/** Tarjeta "Personal en obra" de Inicio: título, badge "12/15" y contadores. */
@Composable
fun TarjetaPersonalEnObra(
    resumen: ResumenAsistencia,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Borde, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Personal en obra",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
                BadgeEstado(
                    texto = resumen.progreso,
                    fondo = AzulCorporativo,
                    colorTexto = TextoSobreAzul,
                    tamanoTexto = 14.sp
                )
            }
            FilaContadores {
                ContadorInterno("Presentes", resumen.presentes, Modifier.weight(1f))
                ContadorInterno("Faltantes", resumen.faltantes, Modifier.weight(1f))
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFEDF3FA)
@Composable
fun TarjetaPersonalEnObraPreview() {
    SmartVoltTheme(dynamicColor = false) {
        TarjetaPersonalEnObra(
            resumen = ResumenAsistencia(asignados = 15, presentes = 12, faltantes = 3, porRevisar = 5),
            modifier = Modifier.padding(16.dp)
        )
    }
}