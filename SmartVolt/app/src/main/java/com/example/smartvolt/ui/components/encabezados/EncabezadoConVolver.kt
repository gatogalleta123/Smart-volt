package com.example.smartvolt.ui.components.encabezados

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.ui.theme.AzulRey
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.TextoSobreAzul

/** Barra azul con flecha atrás para pantallas apiladas (detalle, revisiones, historial). */
@Composable
fun EncabezadoConVolver(
    titulo: String,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(AzulRey)
            .statusBarsPadding()
            .padding(horizontal = 4.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onVolver) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver",
                tint = TextoSobreAzul
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = titulo,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextoSobreAzul
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EncabezadoConVolverPreview() {
    SmartVoltTheme(dynamicColor = false) {
        EncabezadoConVolver(titulo = "Detalle del trabajador", onVolver = {})
    }
}