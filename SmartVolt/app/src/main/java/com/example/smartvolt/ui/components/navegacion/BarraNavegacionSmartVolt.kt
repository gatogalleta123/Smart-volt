package com.example.smartvolt.ui.components.navegacion

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal

data class ItemNavegacion(
    val ruta: String,
    val etiqueta: String,
    val icono: ImageVector
)

@Composable
fun BarraNavegacionSmartVolt(
    items: List<ItemNavegacion>,
    rutaActual: String?,
    onNavegar: (String) -> Unit
) {
    NavigationBar(containerColor = Superficie) {
        items.forEach { item ->
            NavigationBarItem(
                selected = rutaActual == item.ruta,
                onClick = { if (rutaActual != item.ruta) onNavegar(item.ruta) },
                label = { Text(text = item.etiqueta, fontSize = 10.sp) },
                icon = { Icon(imageVector = item.icono, contentDescription = item.etiqueta) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = TextoPrincipal,
                    selectedTextColor = TextoPrincipal,
                    unselectedIconColor = TextoPrincipal,
                    unselectedTextColor = TextoPrincipal,
                    indicatorColor = FondoPrincipal
                )
            )
        }
    }
}