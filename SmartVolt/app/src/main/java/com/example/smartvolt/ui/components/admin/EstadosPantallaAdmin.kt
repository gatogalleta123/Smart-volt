package com.example.smartvolt.ui.components.admin

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.model.domain.EstadoCarga
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.FondoError
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario

/**
 * Envoltorio único de estados para TODAS las pantallas del administrador:
 * cargando, vacío, error, sin conexión o contenido.
 * [recurso] completa los textos ("Cargando asistencia…", "No pudimos cargar asistencia").
 */
@Composable
fun <T> ContenidoConEstado(
    estado: EstadoCarga<T>,
    recurso: String,
    vacioTitulo: String,
    vacioMensaje: String,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier,
    vacioAccion: (@Composable () -> Unit)? = null,
    contenido: @Composable (T) -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (estado) {
            is EstadoCarga.Exito -> contenido(estado.datos)

            is EstadoCarga.Cargando -> CentradoAdmin {
                TarjetaEstadoAdmin {
                    CircularProgressIndicator(color = AzulCorporativo)
                    Text(text = "Cargando $recurso…", fontSize = 15.sp, color = TextoSecundario)
                }
            }

            is EstadoCarga.Vacio -> CentradoAdmin {
                TarjetaVacioAdmin(vacioTitulo, vacioMensaje, vacioAccion)
            }

            is EstadoCarga.Fallo -> CentradoAdmin {
                TarjetaEstadoAdmin {
                    Icon(Icons.Outlined.Warning, contentDescription = null, tint = Error, modifier = Modifier.size(44.dp))
                    TextosEstado("No pudimos cargar $recurso", "Revisa tu conexión e inténtalo otra vez.")
                    BotonAdmin("Reintentar", onReintentar, estilo = EstiloBotonAdmin.AMARILLO)
                }
            }

            is EstadoCarga.SinConexion -> Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                BannerSinConexionAdmin()
                CentradoAdmin(Modifier.weight(1f)) {
                    TarjetaEstadoAdmin {
                        Icon(Icons.Outlined.Warning, contentDescription = null, tint = Error, modifier = Modifier.size(44.dp))
                        TextosEstado(
                            "Conexión necesaria",
                            "Esta vista requiere conexión. No se muestran datos desactualizados."
                        )
                        BotonAdmin("Reintentar", onReintentar, estilo = EstiloBotonAdmin.AMARILLO)
                    }
                }
            }
        }
    }
}

@Composable
private fun CentradoAdmin(modifier: Modifier = Modifier, contenido: @Composable () -> Unit) {
    Box(
        modifier = modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center
    ) { contenido() }
}

@Composable
private fun TarjetaEstadoAdmin(contenido: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = contenido
        )
    }
}

@Composable
private fun ColumnScope.TextosEstado(titulo: String, mensaje: String) {
    Spacer(modifier = Modifier.height(12.dp))
    Text(text = titulo, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal, textAlign = TextAlign.Center)
    Spacer(modifier = Modifier.height(8.dp))
    Text(text = mensaje, fontSize = 15.sp, color = TextoSecundario, textAlign = TextAlign.Center)
    Spacer(modifier = Modifier.height(16.dp))
}

/** Tarjeta "No hay ..." reutilizable (también para filtros que no encuentran resultados). */
@Composable
fun TarjetaVacioAdmin(
    titulo: String,
    mensaje: String,
    accion: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = AzulCorporativo, modifier = Modifier.size(44.dp))
            TextosEstado(titulo, mensaje)
            if (accion != null) accion()
        }
    }
}

/** Franja roja "No tienes conexión" que aparece arriba cuando falla la red. */
@Composable
fun BannerSinConexionAdmin(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = FondoError),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.WifiOff, contentDescription = null, tint = Error, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("No tienes conexión", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Error)
                Text("Conéctate para consultar datos actualizados.", fontSize = 13.sp, color = Error)
            }
        }
    }
}
