package com.example.smartvolt.ui.components.filtros

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Borde
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.ui.theme.TextoSobreAzul

/** Fila de chips de filtro con selección única. */
@Composable
fun <T> FiltroChips(
    opciones: List<T>,
    seleccionada: T,
    etiqueta: (T) -> String,
    onSeleccionar: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(opciones) { opcion ->
            val activa = opcion == seleccionada
            FilterChip(
                selected = activa,
                onClick = { onSeleccionar(opcion) },
                label = {
                    Text(
                        text = etiqueta(opcion),
                        fontSize = 14.sp,
                        fontWeight = if (activa) FontWeight.Bold else FontWeight.Medium
                    )
                },
                shape = RoundedCornerShape(8.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Superficie,
                    labelColor = TextoSecundario,
                    selectedContainerColor = AzulCorporativo,
                    selectedLabelColor = TextoSobreAzul
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = activa,
                    borderColor = Borde,
                    selectedBorderColor = AzulCorporativo
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FiltroChipsPreview() {
    SmartVoltTheme(dynamicColor = false) {
        FiltroChips(
            opciones = listOf("Todos", "Presentes", "Faltantes", "Pendientes"),
            seleccionada = "Todos",
            etiqueta = { it },
            onSeleccionar = {}
        )
    }
}