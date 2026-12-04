package com.example.smartvolt.ui.components.calendario

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.model.domain.DIAS_SEMANA_LUNES
import com.example.smartvolt.model.domain.EstadoDiaAsistencia
import com.example.smartvolt.model.domain.celdasDelMes
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Borde
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.ui.theme.TextoSobreAzul

/**
 * Calendario del historial (semana L-D). Los datos llegan por parámetro:
 * [estadosDia] (clave = día 1..31) y [diaSeleccionado] vienen del ViewModel.
 */
@Composable
fun CalendarioHistorialCard(
    titulo: String,
    anio: Int,
    mes: Int,
    estadosDia: Map<Int, EstadoDiaAsistencia>,
    diaSeleccionado: Int?,
    diaHoy: Int?,
    onMesAnterior: () -> Unit,
    onMesSiguiente: () -> Unit,
    onDiaClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val semanas = remember(anio, mes) { celdasDelMes(anio, mes).chunked(7) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Borde, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onMesAnterior) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Mes anterior",
                        tint = AzulCorporativo
                    )
                }
                Text(
                    text = titulo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoPrincipal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onMesSiguiente) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Mes siguiente",
                        tint = AzulCorporativo
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                DIAS_SEMANA_LUNES.forEach { letra ->
                    Text(
                        text = letra,
                        fontSize = 14.sp,
                        color = TextoSecundario,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            semanas.forEach { semana ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    semana.forEach { dia ->
                        CeldaDiaHistorial(
                            dia = dia,
                            estado = estadosDia[dia],
                            seleccionado = dia != 0 && dia == diaSeleccionado,
                            esHoy = dia != 0 && dia == diaHoy,
                            onClick = { onDiaClick(dia) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            LeyendaCalendario()
        }
    }
}

@Composable
private fun CeldaDiaHistorial(
    dia: Int,
    estado: EstadoDiaAsistencia?,
    seleccionado: Boolean,
    esHoy: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fondo by animateColorAsState(
        targetValue = if (seleccionado) AzulCorporativo else Color.Transparent,
        label = "fondo_dia_$dia"
    )
    val colorTexto = when {
        seleccionado -> TextoSobreAzul
        estado == EstadoDiaAsistencia.ASISTIDO || estado == EstadoDiaAsistencia.HOY -> AzulCorporativo
        estado == EstadoDiaAsistencia.AUSENTE -> Error
        estado == EstadoDiaAsistencia.NO_LABORAL -> TextoSecundario.copy(alpha = 0.6f)
        else -> TextoPrincipal
    }

    Box(
        modifier = modifier.padding(vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        if (dia == 0) {
            Spacer(modifier = Modifier.size(40.dp))
        } else {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(fondo)
                    .then(
                        if (esHoy && !seleccionado) Modifier.border(1.5.dp, AzulCorporativo, CircleShape)
                        else Modifier
                    )
                    .clickable(onClick = onClick)
                    .semantics { contentDescription = "Día $dia" },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = dia.toString(),
                    fontSize = 16.sp,
                    fontWeight = if (seleccionado || esHoy) FontWeight.Bold else FontWeight.Normal,
                    color = colorTexto
                )
            }
        }
    }
}

@Composable
private fun LeyendaCalendario() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ItemLeyenda(texto = "Asistido") {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(AzulCorporativo))
        }
        ItemLeyenda(texto = "Ausente") {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).border(1.5.dp, Error, CircleShape))
        }
        ItemLeyenda(texto = "No laboral") {
            Text(text = "–", fontSize = 14.sp, color = TextoSecundario)
        }
    }
}

@Composable
private fun ItemLeyenda(texto: String, marcador: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        marcador()
        Spacer(modifier = Modifier.size(6.dp))
        Text(text = texto, fontSize = 13.sp, color = TextoSecundario)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFEDF3FA)
@Composable
fun CalendarioHistorialCardPreview() {
    SmartVoltTheme(dynamicColor = false) {
        CalendarioHistorialCard(
            titulo = "Diciembre 2026",
            anio = 2026,
            mes = 11,
            estadosDia = mapOf(
                1 to EstadoDiaAsistencia.ASISTIDO,
                2 to EstadoDiaAsistencia.ASISTIDO,
                3 to EstadoDiaAsistencia.HOY
            ),
            diaSeleccionado = 3,
            diaHoy = 3,
            onMesAnterior = {},
            onMesSiguiente = {},
            onDiaClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}