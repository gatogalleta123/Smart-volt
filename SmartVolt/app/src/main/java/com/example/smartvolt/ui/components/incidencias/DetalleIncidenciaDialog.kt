package com.example.smartvolt.ui.components.incidencias

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.smartvolt.model.domain.Incidencia
import com.example.smartvolt.model.domain.etiquetaCorta
import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import com.example.smartvolt.ui.components.botones.BotonContorno
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.ui.theme.TextoSobreAzul
import com.example.smartvolt.ui.util.fechaCorta

/**
 * Detalle de una incidencia. No aprueba ni elimina la marca:
 * [onRevisar] lleva al detalle del trabajador para contrastar antecedentes.
 */
@Composable
fun DetalleIncidenciaDialog(
    incidencia: Incidencia,
    onRevisar: () -> Unit,
    onVolver: () -> Unit
) {
    Dialog(
        onDismissRequest = onVolver,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ContenidoDetalleIncidencia(incidencia, onRevisar, onVolver)
    }
}

@Composable
private fun ContenidoDetalleIncidencia(
    incidencia: Incidencia,
    onRevisar: () -> Unit,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Superficie)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Detalle de la incidencia",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextoPrincipal
        )
        BadgePendiente()
        Text(
            text = "${incidencia.trabajadorNombre} · ${incidencia.trabajadorCargo}",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextoPrincipal
        )
        Column {
            Text(
                text = "${incidencia.tipoMarca.etiquetaCorta()} · " +
                        "${fechaCorta(incidencia.fechaIso)} · ${incidencia.hora}",
                fontSize = 15.sp,
                color = TextoSecundario
            )
            Text(
                text = "${incidencia.faena} · ID ${incidencia.id}",
                fontSize = 15.sp,
                color = TextoSecundario
            )
        }
        Text(
            text = incidencia.tipo.titulo,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextoPrincipal
        )
        Text(
            text = incidencia.descripcion,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = TextoSecundario
        )
        Text(
            text = "La marca se conserva sin cambios. «Revisar» abre el detalle del trabajador " +
                    "para contrastar los antecedentes; no aprueba ni elimina la marca.",
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = TextoSecundario
        )
        Button(
            onClick = onRevisar,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AzulCorporativo,
                contentColor = TextoSobreAzul
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(text = "Revisar", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        BotonContorno(texto = "Volver", onClick = onVolver, modifier = Modifier.fillMaxWidth())
    }
}

@Preview(showBackground = true, name = "Detalle de incidencia")
@Composable
fun DetalleIncidenciaPreview() {
    SmartVoltTheme(dynamicColor = false) {
        ContenidoDetalleIncidencia(
            incidencia = DatosMockSupervisor.incidencias.first(),
            onRevisar = {},
            onVolver = {}
        )
    }
}