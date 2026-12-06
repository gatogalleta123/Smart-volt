package com.example.smartvolt.ui.view.admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvolt.model.domain.FormatoAdmin
import com.example.smartvolt.ui.components.admin.BotonAdmin
import com.example.smartvolt.ui.components.admin.ContenidoConEstado
import com.example.smartvolt.ui.components.admin.EncabezadoPantallaAdmin
import com.example.smartvolt.ui.components.admin.EstiloBotonAdmin
import com.example.smartvolt.ui.components.admin.ItemRemuneracionAdmin
import com.example.smartvolt.ui.components.admin.TarjetaResumenOscuraAdmin
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.viewmodel.AdminRemuneracionesViewModel

/** Remuneraciones: solo lectura. Lleva el ícono de moneda en el título. */
@Composable
fun RemuneracionesAdminView(viewModel: AdminRemuneracionesViewModel = viewModel()) {
    val estado by viewModel.estado.collectAsState()
    val contexto = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().background(FondoPrincipal)) {
        EncabezadoPantallaAdmin(
            titulo = "Remuneraciones",
            icono = Icons.Filled.MonetizationOn,
            subtitulo = "Solo lectura · Valores ficticios en CLP"
        )
        ContenidoConEstado(
            estado = estado,
            recurso = "remuneraciones",
            vacioTitulo = "No hay remuneraciones para este período",
            vacioMensaje = "Cambia el período para consultar otros registros.",
            onReintentar = viewModel::cargar,
            modifier = Modifier.weight(1f),
            vacioAccion = { BotonAdmin("Cambiar periodo", viewModel::cambiarPeriodo) }
        ) { r ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    TarjetaResumenOscuraAdmin(
                        titulo = r.periodo,
                        etiqueta = "Total sueldos brutos",
                        valor = FormatoAdmin.pesos(r.totalBruto),
                        lineaInferior = "Líquidos estimados  ${FormatoAdmin.pesos(r.totalLiquido)}",
                        textoBoton = "Cambiar periodo",
                        onBoton = viewModel::cambiarPeriodo
                    )
                }
                items(r.detalle, key = { it.nombre }) { ItemRemuneracionAdmin(it) }
                item {
                    BotonAdmin("↓ Exportar", {
                        Toast.makeText(contexto, "La exportación estará disponible en una próxima versión", Toast.LENGTH_SHORT).show()
                    }, estilo = EstiloBotonAdmin.AZUL_SOLIDO)
                }
                item { Text("Acción ilustrativa para esta presentación.", fontSize = 13.sp, color = TextoSecundario) }
            }
        }
    }
}
