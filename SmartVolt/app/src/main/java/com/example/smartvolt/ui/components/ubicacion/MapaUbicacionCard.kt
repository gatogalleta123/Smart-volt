package com.example.smartvolt.ui.components.ubicacion

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker

/** Mapa con la ubicación actual del trabajador (pantalla Marcaje). */
@Composable
fun MapaUbicacionCard(
    latitud: Double,
    longitud: Double,
    modifier: Modifier = Modifier
) {
    val contexto = LocalContext.current
    val mapa = rememberMapViewSmartVolt(zoomInicial = 18.0)

    AndroidView(
        factory = { mapa },
        update = { vista ->
            val punto = GeoPoint(latitud, longitud)
            vista.controller.setCenter(punto)
            vista.overlays.clear()
            vista.overlays.add(
                Marker(vista).apply {
                    position = punto
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    title = "Tu ubicación"
                }
            )
            // Atribución obligatoria de Mapbox y OpenStreetMap
            vista.overlays.add(CopyrightOverlay(contexto))
            vista.invalidate()
        },
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(16.dp))
    )
}