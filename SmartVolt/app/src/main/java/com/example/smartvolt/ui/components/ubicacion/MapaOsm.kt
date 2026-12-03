package com.example.smartvolt.ui.components.ubicacion

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.smartvolt.BuildConfig
import org.osmdroid.tileprovider.tilesource.ITileSource
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.MapView

/**
 * Mosaicos de Mapbox (Static Tiles API). Cambia "streets-v12" por otro estilo si quieres:
 * "light-v11" (claro y sobrio), "outdoors-v12" o "satellite-streets-v12".
 */
private val TilesMapbox = object : OnlineTileSourceBase(
    "MapboxStreets",
    0,
    22,
    256,
    "",
    arrayOf("https://api.mapbox.com/styles/v1/mapbox/streets-v12/tiles/256/"),
    "© Mapbox contributors"
) {
    // Mapbox usa el orden z/x/y
    override fun getTileURLString(pMapTileIndex: Long): String =
        baseUrl +
                MapTileIndex.getZoom(pMapTileIndex) + "/" +
                MapTileIndex.getX(pMapTileIndex) + "/" +
                MapTileIndex.getY(pMapTileIndex) +
                "?access_token=" + BuildConfig.MAPBOX_TOKEN
}

/** Mapbox si hay token en local.properties; si no, OpenStreetMap estándar. */
internal fun fuenteDeTeselas(): ITileSource =
    if (BuildConfig.MAPBOX_TOKEN.isBlank()) TileSourceFactory.MAPNIK else TilesMapbox

/**
 * Crea un MapView configurado y enlazado al ciclo de vida de la pantalla.
 * Lo usan MapaUbicacionCard (trabajador) y MapaFaenaCard (supervisor).
 */
@SuppressLint("ClickableViewAccessibility")
@Composable
internal fun rememberMapViewSmartVolt(zoomInicial: Double): MapView {
    val contexto = LocalContext.current
    val ciclo = LocalLifecycleOwner.current

    val mapa = remember {
        MapView(contexto).apply {
            setTileSource(fuenteDeTeselas())
            setMultiTouchControls(true)
            isTilesScaledToDpi = true   // evita que las etiquetas se vean diminutas
            controller.setZoom(zoomInicial)
            // Dentro de una lista con scroll, el arrastre lo recibe el mapa y no la lista
            setOnTouchListener { vista, _ ->
                vista.parent?.requestDisallowInterceptTouchEvent(true)
                false
            }
        }
    }

    // El MapView debe recibir los eventos de ciclo de vida de la Activity
    DisposableEffect(ciclo) {
        val observador = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> mapa.onResume()
                Lifecycle.Event.ON_PAUSE -> mapa.onPause()
                else -> Unit
            }
        }
        ciclo.lifecycle.addObserver(observador)
        onDispose {
            ciclo.lifecycle.removeObserver(observador)
            mapa.onDetach()
        }
    }
    return mapa
}