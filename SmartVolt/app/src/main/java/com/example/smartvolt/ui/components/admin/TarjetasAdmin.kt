package com.example.smartvolt.ui.components.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.ui.theme.AmarilloPrincipal
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.AzulMarino
import com.example.smartvolt.ui.theme.AzulRey
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.ui.theme.TextoSobreAzul

/** Tarjeta blanca con ícono, título, subtítulo y flecha ">". Faena actual y opciones de Gestión. */
@Composable
fun TarjetaNavegacionAdmin(
    icono: ImageVector,
    titulo: String,
    subtitulo: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icono, contentDescription = null, tint = AzulCorporativo, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(titulo, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                Text(subtitulo, fontSize = 13.sp, color = TextoSecundario)
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Abrir",
                tint = AzulCorporativo, modifier = Modifier.size(28.dp)
            )
        }
    }
}

/** Número grande con punto de color y etiqueta (Asistidos hoy / Ausentes / Solicitudes). */
@Composable
fun TarjetaMetricaAdmin(valor: Int, etiqueta: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxHeight().padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(valor.toString(), fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = color)
                Box(modifier = Modifier.padding(top = 6.dp).size(8.dp).clip(CircleShape).background(color))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(etiqueta, fontSize = 14.sp, color = TextoSecundario)
        }
    }
}

/** Tarjeta oscura (como "Horas extra del mes" del trabajador): Horas extra y Remuneraciones. */
@Composable
fun TarjetaResumenOscuraAdmin(
    titulo: String,
    valor: String,
    lineaInferior: String,
    textoBoton: String,
    onBoton: () -> Unit,
    modifier: Modifier = Modifier,
    etiqueta: String? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AzulMarino)
            .padding(20.dp)
    ) {
        Text(titulo, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextoSobreAzul)
        if (etiqueta != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(etiqueta, fontSize = 14.sp, color = TextoSobreAzul.copy(alpha = 0.9f))
        } else {
            Spacer(modifier = Modifier.height(10.dp))
        }
        Text(valor, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = TextoSobreAzul)
        Spacer(modifier = Modifier.height(8.dp))
        Text(lineaInferior, fontSize = 14.sp, color = TextoSobreAzul)
        Spacer(modifier = Modifier.height(16.dp))
        BotonAdmin(textoBoton, onBoton, estilo = EstiloBotonAdmin.CONTORNO_AZUL)
    }
}

/** Aviso: "Último aviso enviado" en Inicio y cada ítem de "Avisos enviados". */
@Composable
fun AvisoCardAdmin(titulo: String, mensaje: String, meta: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
            Spacer(modifier = Modifier.height(8.dp))
            Text(mensaje, fontSize = 15.sp, color = TextoPrincipal)
            Spacer(modifier = Modifier.height(10.dp))
            Text(meta, fontSize = 12.sp, color = TextoSecundario)
        }
    }
}

/** Tarjeta azul con anillo amarillo de porcentaje (Asistencia por faena). */
@Composable
fun ResumenFaenaCard(
    porcentaje: Float,
    nombre: String,
    detalle: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AzulRey)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(84.dp)) {
            CircularProgressIndicator(
                progress = { porcentaje.coerceIn(0f, 1f) },
                modifier = Modifier.size(84.dp),
                color = AmarilloPrincipal,
                trackColor = TextoSobreAzul.copy(alpha = 0.15f),
                strokeWidth = 7.dp
            )
            Text("${(porcentaje * 100).toInt()}%", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextoSobreAzul)
        }
        Spacer(modifier = Modifier.width(20.dp))
        Column {
            Text(nombre, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextoSobreAzul)
            Spacer(modifier = Modifier.height(4.dp))
            Text(detalle, fontSize = 14.sp, color = TextoSobreAzul.copy(alpha = 0.9f))
        }
    }
}
