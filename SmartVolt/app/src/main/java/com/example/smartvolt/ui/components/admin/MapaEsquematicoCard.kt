package com.example.smartvolt.ui.components.admin

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.SuperficieSecundaria
import com.example.smartvolt.ui.theme.TextoSecundario

/**
 * Mapa esquemático (ficticio) con el perímetro de la faena. No usa ubicaciones reales de personas.
 * El círculo escala con [radioMetros] (se actualiza en vivo en los formularios de faena).
 */
@Composable
fun MapaEsquematicoCard(radioMetros: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(20.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(210.dp)) {
            drawRect(color = SuperficieSecundaria, size = Size(size.width, size.height))
            val calle = Color.White
            val grosor = 14.dp.toPx()
            // Calles verticales y horizontales
            listOf(0.22f, 0.78f).forEach { x ->
                drawRect(calle, Offset(size.width * x - grosor / 2, 0f), Size(grosor, size.height))
            }
            listOf(0.2f, 0.8f).forEach { y ->
                drawRect(calle, Offset(0f, size.height * y - grosor / 2), Size(size.width, grosor))
            }
            // Perímetro
            val fraccion = (radioMetros / 400f).coerceIn(0.12f, 0.45f)
            val radio = size.minDimension * fraccion
            val centro = Offset(size.width / 2, size.height / 2)
            drawCircle(AzulCorporativo.copy(alpha = 0.16f), radius = radio, center = centro)
            drawCircle(
                AzulCorporativo, radius = radio, center = centro,
                style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
            )
        }
        Icon(
            imageVector = Icons.Outlined.LocationOn, contentDescription = "Ubicación de referencia",
            tint = AzulCorporativo, modifier = Modifier.align(Alignment.Center).size(36.dp)
        )
        Text(
            text = "Mapa esquemático · Referencia ficticia", fontSize = 12.sp, color = TextoSecundario,
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
        )
    }
}
