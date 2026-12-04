package com.example.smartvolt.ui.components.ubicacion

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.smartvolt.geo.EsquemaFaena
import com.example.smartvolt.geo.PosicionEsquema
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.SuperficieSecundaria

/**
 * Esquema ficticio de la faena: manzanas, calles y perímetro punteado.
 * No usa mapas ni ubicaciones reales; solo ubica el pin según [posicion].
 */
@Composable
fun EsquemaFaena(
    posicion: PosicionEsquema,
    dentroDelPerimetro: Boolean,
    modifier: Modifier = Modifier
) {
    val x by animateFloatAsState(targetValue = posicion.x, label = "pin_x")
    val y by animateFloatAsState(targetValue = posicion.y, label = "pin_y")
    val colorPin = if (dentroDelPerimetro) AzulCorporativo else Error
    val tamanoPin = 36.dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(24.dp))
            .background(SuperficieSecundaria)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val lado = size.minDimension
            val radioEsquina = CornerRadius(lado * 0.03f)

            // Calles
            drawRoundRect(
                color = FondoPrincipal,
                topLeft = Offset(lado * 0.46f, 0f),
                size = Size(lado * 0.08f, lado),
                cornerRadius = radioEsquina
            )
            drawRoundRect(
                color = FondoPrincipal,
                topLeft = Offset(0f, lado * 0.46f),
                size = Size(lado, lado * 0.08f),
                cornerRadius = radioEsquina
            )

            // Manzanas
            listOf(0.06f to 0.06f, 0.60f to 0.06f, 0.06f to 0.60f, 0.60f to 0.60f)
                .forEach { (fx, fy) ->
                    drawRoundRect(
                        color = Superficie,
                        topLeft = Offset(lado * fx, lado * fy),
                        size = Size(lado * 0.34f, lado * 0.34f),
                        cornerRadius = radioEsquina
                    )
                }

            // Perímetro de la faena
            val centro = Offset(lado / 2f, lado / 2f)
            val radio = lado * EsquemaFaena.FRACCION_PERIMETRO
            drawCircle(color = AzulCorporativo.copy(alpha = 0.10f), radius = radio, center = centro)
            drawCircle(
                color = AzulCorporativo,
                radius = radio,
                center = centro,
                style = Stroke(
                    width = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f))
                )
            )
        }

        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = if (dentroDelPerimetro) "Marca dentro del perímetro" else "Marca fuera del perímetro",
            tint = colorPin,
            modifier = Modifier
                .size(tamanoPin)
                .offset(
                    x = maxWidth * x - tamanoPin / 2,
                    y = maxHeight * y - tamanoPin
                )
        )
    }
}

@Preview(showBackground = true, name = "Dentro")
@Composable
fun EsquemaFaenaDentroPreview() {
    SmartVoltTheme(dynamicColor = false) {
        EsquemaFaena(
            posicion = PosicionEsquema(0.38f, 0.30f, fueraDeEscala = false),
            dentroDelPerimetro = true,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, name = "Fuera")
@Composable
fun EsquemaFaenaFueraPreview() {
    SmartVoltTheme(dynamicColor = false) {
        EsquemaFaena(
            posicion = PosicionEsquema(0.5f, 0.05f, fueraDeEscala = true),
            dentroDelPerimetro = false,
            modifier = Modifier.padding(16.dp)
        )
    }
}