package com.example.smartvolt.ui.components.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.smartvolt.ui.theme.AvatarFondo
import com.example.smartvolt.ui.theme.AvatarIcono
import com.example.smartvolt.ui.theme.SmartVoltTheme

/** Avatar circular genérico (sin botón de edición) para listas y detalles de trabajadores. */
@Composable
fun AvatarTrabajador(
    modifier: Modifier = Modifier,
    tamano: Dp = 48.dp
) {
    Box(
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .background(AvatarFondo),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Person,
            contentDescription = null,
            tint = AvatarIcono,
            modifier = Modifier.size(tamano * 0.6f)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AvatarTrabajadorPreview() {
    SmartVoltTheme(dynamicColor = false) {
        AvatarTrabajador(tamano = 96.dp)
    }
}