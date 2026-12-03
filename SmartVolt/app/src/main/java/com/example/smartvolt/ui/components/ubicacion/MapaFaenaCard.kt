package com.example.smartvolt.ui.components.ubicacion

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.smartvolt.geo.Perimetro
import com.example.smartvolt.model.domain.PuntoMapa
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Borde
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.Exito
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoSecundario
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon

/** Mapa de la faena: perímetro (geocerca) y marcas de hoy, verdes dentro y rojas fuera. */
@Composable
fun MapaFaenaCard(
    perimetro: Perimetro,
    puntos: List<PuntoMapa>,
    modifier: Modifier = Modifier
) {
    val contexto = LocalContext.current
    val mapa = rememberMapViewSmartVolt(zoomInicial = 16.5)
    val colorDentro = Exito.toArgb()
    val colorFuera = Error.toArgb()
    val colorPerimetro = AzulCorporativo.toArgb()
    val rellenoPerimetro = AzulCorporativo.copy(alpha = 0.15f).toArgb()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Borde, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        AndroidView(
            factory = { mapa },
            update = { vista ->
                val centro = GeoPoint(perimetro.latCentro, perimetro.lonCentro)
                vista.controller.setCenter(centro)
                vista.overlays.clear()

                // Perímetro circular de la faena
                vista.overlays.add(
                    Polygon(vista).apply {
                        setPoints(Polygon.pointsAsCircle(centro, perimetro.radioMetros))
                        fillPaint.color = rellenoPerimetro
                        outlinePaint.color = colorPerimetro
                        outlinePaint.strokeWidth = 4f
                        title = perimetro.nombre
                    }
                )

                // Un marcador por trabajador, coloreado según su posición
                puntos.forEach { punto ->
                    vista.overlays.add(
                        Marker(vista).apply {
                            position = GeoPoint(punto.latitud, punto.longitud)
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            title = punto.nombre
                            snippet = "Entrada ${punto.hora}"
                            // Copia del ícono por defecto para no teñir el compartido
                            icon = icon?.constantState?.newDrawable()?.mutate()?.apply {
                                setTint(if (punto.dentroDelPerimetro) colorDentro else colorFuera)
                            }
                        }
                    )
                }

                vista.overlays.add(CopyrightOverlay(contexto))
                vista.invalidate()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
        )

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ItemLeyenda(color = Exito, texto = "Dentro")
                ItemLeyenda(color = Error, texto = "Fuera")
                ItemLeyenda(color = AzulCorporativo, texto = "Perímetro")
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Coordenadas sintéticas de demostración.",
                fontSize = 12.sp,
                color = TextoSecundario
            )
        }
    }
}

@Composable
private fun ItemLeyenda(color: Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = texto, fontSize = 13.sp, color = TextoSecundario)
    }
}