package com.example.smartvolt.ui.components.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.model.domain.AsistenciaMesItem
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import kotlinx.coroutines.launch

/** Popup "Asistencias de diciembre" (mismo patrón que DetalleAsistenciasSheet del trabajador). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleAsistenciasAdminSheet(
    mes: String,
    resumen: String,
    items: List<AsistenciaMesItem>,
    nota: String,
    onDismiss: () -> Unit
) {
    val estado = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    fun cerrar() {
        scope.launch { estado.hide() }.invokeOnCompletion { if (!estado.isVisible) onDismiss() }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = estado, containerColor = Superficie) {
        LazyColumn(
            modifier = Modifier.navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("Asistencias de $mes", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                Spacer(modifier = Modifier.height(6.dp))
                Text(resumen, fontSize = 14.sp, color = TextoSecundario)
            }
            items(items) { fila ->
                ItemMarcaAdmin(fila.nombre, fila.detalle, fila.hora, fila.estado)
            }
            item {
                Text(nota, fontSize = 13.sp, color = TextoSecundario)
                Spacer(modifier = Modifier.height(6.dp))
                BotonAdmin("Cerrar", { cerrar() }, estilo = EstiloBotonAdmin.CONTORNO_AZUL)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
