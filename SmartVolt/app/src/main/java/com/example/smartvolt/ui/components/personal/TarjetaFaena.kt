package com.example.smartvolt.ui.components.personal

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.model.domain.Faena
import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import com.example.smartvolt.ui.theme.Borde
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario

/** Datos de la faena: nombre, dirección, supervisor y momento de la consulta. */
@Composable
fun TarjetaFaena(
    faena: Faena,
    momento: String,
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
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = faena.nombre,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextoPrincipal
            )
            Text(text = faena.direccion, fontSize = 14.sp, color = TextoSecundario)
            Text(text = "Supervisor: ${faena.nombreSupervisor}", fontSize = 14.sp, color = TextoSecundario)
            Text(text = momento, fontSize = 14.sp, color = TextoSecundario)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFEDF3FA)
@Composable
fun TarjetaFaenaPreview() {
    SmartVoltTheme(dynamicColor = false) {
        TarjetaFaena(
            faena = DatosMockSupervisor.faena,
            momento = "Hoy · 3 dic 2026 · 09:30",
            modifier = Modifier.padding(16.dp)
        )
    }
}