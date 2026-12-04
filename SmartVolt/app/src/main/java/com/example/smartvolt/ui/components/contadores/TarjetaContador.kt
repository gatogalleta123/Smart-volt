package com.example.smartvolt.ui.components.contadores

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Advertencia
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.Exito
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.SuperficieSecundaria
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario

/** Fila que reparte el ancho entre contadores. Cada hijo usa Modifier.weight(1f). */
@Composable
fun FilaContadores(
    modifier: Modifier = Modifier,
    contenido: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = contenido
    )
}

/** Tarjeta con un número grande de color y su etiqueta debajo. */
@Composable
fun TarjetaContador(
    valor: Int,
    etiqueta: String,
    colorValor: Color,
    modifier: Modifier = Modifier,
    sufijo: String = ""
) {
    // Parte en 0 y sube hasta el valor: da la animación de entrada
    var objetivo by remember { mutableIntStateOf(0) }
    LaunchedEffect(valor) { objetivo = valor }
    val animado by animateIntAsState(
        targetValue = objetivo,
        animationSpec = tween(durationMillis = 600),
        label = "contador_$etiqueta"
    )

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(text = "$animado$sufijo", fontSize = 32.sp, color = colorValor)
            Text(text = etiqueta, fontSize = 14.sp, color = TextoSecundario)
        }
    }
}

/** Recuadro gris con etiqueta arriba y valor en negrita (tarjeta "Personal en obra"). */
@Composable
fun ContadorInterno(
    etiqueta: String,
    valor: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SuperficieSecundaria)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(text = etiqueta, fontSize = 14.sp, color = TextoSecundario)
        Text(
            text = valor.toString(),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextoPrincipal
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFDCE5F1)
@Composable
fun ContadoresPreview() {
    SmartVoltTheme(dynamicColor = false) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            FilaContadores {
                TarjetaContador(12, "Presentes", Exito, Modifier.weight(1f))
                TarjetaContador(3, "Faltantes", Error, Modifier.weight(1f))
                TarjetaContador(5, "Por revisar", Advertencia, Modifier.weight(1f))
            }
            FilaContadores {
                TarjetaContador(15, "Asignados", AzulCorporativo, Modifier.weight(1f))
                ContadorInterno("Presentes", 12, Modifier.weight(1f))
            }
        }
    }
}