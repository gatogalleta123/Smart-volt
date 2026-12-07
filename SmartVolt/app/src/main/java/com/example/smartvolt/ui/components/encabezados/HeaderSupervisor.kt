package com.example.smartvolt.ui.components.encabezados

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.QrCodeScanner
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
import com.example.smartvolt.ui.util.fechaCabecera

/** Encabezado de las pantallas del supervisor: menú, saludo con fecha y acceso al QR de faena. */
@Composable
fun HeaderSupervisor(
    nombre: String,
    modifier: Modifier = Modifier,
    fecha: String = fechaCabecera(),
    onMenuClick: () -> Unit = {},
    onQrClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(AzulRey)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onMenuClick) {
            Icon(
                imageVector = Icons.Filled.Menu,
                contentDescription = "Abrir perfil del supervisor",
                tint = TextoSobreAzul,
                modifier = Modifier.size(32.dp)
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        ) {
            Text(
                text = "Hola, $nombre!",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextoSobreAzul
            )
            Text(
                text = fecha,
                fontSize = 14.sp,
                color = TextoSobreAzul.copy(alpha = 0.8f)
            )
        }
        IconButton(onClick = onQrClick) {
            Icon(
                imageVector = Icons.Outlined.QrCodeScanner,
                contentDescription = "Mostrar código QR de la faena",
                tint = TextoSobreAzul,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HeaderSupervisorPreview() {
    SmartVoltTheme(dynamicColor = false) {
        HeaderSupervisor(nombre = "Andrés")
    }
}