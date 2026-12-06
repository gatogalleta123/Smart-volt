package com.example.smartvolt.ui.components.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.viewmodel.MensajeAdmin

/**
 * Diálogo del administrador: ícono, título, mensaje, botón amarillo y (opcional) botón "Cancelar".
 * [contenido] permite insertar un campo (por ejemplo el motivo de rechazo).
 */
@Composable
fun DialogoAdmin(
    icono: ImageVector,
    titulo: String,
    mensaje: String,
    textoPrimario: String,
    onPrimario: () -> Unit,
    onCerrar: () -> Unit,
    modifier: Modifier = Modifier,
    textoSecundario: String? = null,
    primarioHabilitado: Boolean = true,
    contenido: (@Composable () -> Unit)? = null
) {
    Dialog(
        onDismissRequest = onCerrar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = modifier
                .padding(horizontal = 32.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Superficie)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icono, contentDescription = null, tint = AzulCorporativo, modifier = Modifier.size(44.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = titulo, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = TextoPrincipal, textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = mensaje, fontSize = 14.sp, color = TextoSecundario, textAlign = TextAlign.Center)
            if (contenido != null) {
                Spacer(modifier = Modifier.height(16.dp))
                contenido()
            }
            Spacer(modifier = Modifier.height(20.dp))
            BotonAdmin(
                texto = textoPrimario, onClick = onPrimario,
                estilo = EstiloBotonAdmin.AMARILLO, habilitado = primarioHabilitado
            )
            if (textoSecundario != null) {
                Spacer(modifier = Modifier.height(10.dp))
                BotonAdmin(texto = textoSecundario, onClick = onCerrar, estilo = EstiloBotonAdmin.CONTORNO_AZUL)
            }
        }
    }
}

/** Muestra los errores de acciones (sin conexión, regla de negocio) que publican los ViewModels. */
@Composable
fun AlertaMensajeAdmin(mensaje: MensajeAdmin?, onCerrar: () -> Unit) {
    if (mensaje == null) return
    DialogoAdmin(
        icono = Icons.Outlined.Warning,
        titulo = mensaje.titulo,
        mensaje = mensaje.texto,
        textoPrimario = "Entendido",
        onPrimario = onCerrar,
        onCerrar = onCerrar
    )
}
