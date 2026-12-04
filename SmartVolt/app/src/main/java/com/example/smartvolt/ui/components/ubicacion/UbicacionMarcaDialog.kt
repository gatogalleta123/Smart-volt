package com.example.smartvolt.ui.components.ubicacion

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.smartvolt.geo.EsquemaFaena
import com.example.smartvolt.geo.Perimetro
import com.example.smartvolt.model.domain.MarcaPersonal
import com.example.smartvolt.model.domain.aPuntoMapa
import com.example.smartvolt.ui.components.botones.BotonContorno
import com.example.smartvolt.ui.components.comunes.DialogoTarjeta
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.Exito
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario

/** Ubicación de una marca sobre un esquema ficticio de la faena. */
@Composable
fun UbicacionMarcaDialog(
    marca: MarcaPersonal,
    nombreFaena: String,
    perimetro: Perimetro,
    onVolver: () -> Unit
) {
    val latitud = marca.latitud
    val longitud = marca.longitud
    val punto = marca.aPuntoMapa(perimetro)

    DialogoTarjeta(onCerrar = onVolver) {
        Text(
            text = "Ubicación de la marca",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextoPrincipal
        )
        Text(
            text = "$nombreFaena · Esquema de referencia",
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
            color = TextoPrincipal
        )
        Text(
            text = "Esquema ficticio. No representa ubicaciones reales de personas.",
            fontSize = 14.sp,
            color = TextoSecundario
        )

        if (latitud != null && longitud != null && punto != null) {
            EsquemaFaena(
                posicion = EsquemaFaena.posicionEn(latitud, longitud, perimetro),
                dentroDelPerimetro = punto.dentroDelPerimetro
            )
            Text(
                text = if (punto.dentroDelPerimetro) "Dentro del perímetro de la faena"
                else "${punto.metrosFueraDelLimite} m fuera del límite del perímetro",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = if (punto.dentroDelPerimetro) Exito else Error
            )
        } else {
            Text(
                text = "Esta marca no tiene coordenadas registradas.",
                fontSize = 15.sp,
                color = TextoSecundario
            )
        }

        BotonContorno(texto = "Volver", onClick = onVolver, modifier = Modifier.fillMaxWidth())
    }
}