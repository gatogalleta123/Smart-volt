package com.example.smartvolt.ui.components.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.AzulElectrico
import com.example.smartvolt.ui.theme.AzulRey
import com.example.smartvolt.ui.theme.Borde
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.ErrorClaro
import com.example.smartvolt.ui.theme.Exito
import com.example.smartvolt.ui.theme.SmartVoltGradients
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoSobreAmarillo
import com.example.smartvolt.ui.theme.TextoSobreAzul

enum class EstiloBotonAdmin { AZUL, AZUL_SOLIDO, AMARILLO, VERDE, ROJO, CONTORNO_AZUL, CONTORNO_ROJO }

/** Botón tipo píldora único para todas las vistas del administrador (mismo lenguaje que el del trabajador). */
@Composable
fun BotonAdmin(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    estilo: EstiloBotonAdmin = EstiloBotonAdmin.AZUL,
    habilitado: Boolean = true
) {
    val forma = RoundedCornerShape(50)
    val fondo: Brush = when (estilo) {
        EstiloBotonAdmin.AZUL -> Brush.verticalGradient(listOf(AzulElectrico, AzulCorporativo))
        EstiloBotonAdmin.AZUL_SOLIDO -> SolidColor(AzulRey)
        EstiloBotonAdmin.AMARILLO -> SmartVoltGradients.YellowButton
        EstiloBotonAdmin.VERDE -> Brush.verticalGradient(listOf(Color(0xFF3CC15F), Exito))
        EstiloBotonAdmin.ROJO -> Brush.verticalGradient(listOf(ErrorClaro, Error))
        EstiloBotonAdmin.CONTORNO_AZUL, EstiloBotonAdmin.CONTORNO_ROJO -> SolidColor(Superficie)
    }
    val colorTexto = when (estilo) {
        EstiloBotonAdmin.AMARILLO -> TextoSobreAmarillo
        EstiloBotonAdmin.CONTORNO_AZUL -> AzulCorporativo
        EstiloBotonAdmin.CONTORNO_ROJO -> Error
        else -> TextoSobreAzul
    }
    val colorBorde: Color? = when (estilo) {
        EstiloBotonAdmin.CONTORNO_AZUL -> Borde
        EstiloBotonAdmin.CONTORNO_ROJO -> Error
        else -> null
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .alpha(if (habilitado) 1f else 0.5f)
            .clip(forma)
            .background(fondo)
            .then(if (colorBorde != null) Modifier.border(1.dp, colorBorde, forma) else Modifier)
            .clickable(enabled = habilitado, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = texto, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colorTexto)
    }
}
