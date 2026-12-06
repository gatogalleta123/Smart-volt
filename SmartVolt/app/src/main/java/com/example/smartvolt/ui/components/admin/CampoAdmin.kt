package com.example.smartvolt.ui.components.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.SuperficieSecundaria
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario

@Composable
private fun coloresCampoAdmin(soloLectura: Boolean) = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Superficie,
    unfocusedContainerColor = if (soloLectura) SuperficieSecundaria else Superficie,
    disabledContainerColor = Superficie,
    errorContainerColor = Superficie,
    focusedTextColor = TextoPrincipal,
    unfocusedTextColor = TextoPrincipal,
    disabledTextColor = TextoPrincipal,
    errorTextColor = TextoPrincipal,
    focusedLabelColor = AzulCorporativo,
    unfocusedLabelColor = if (soloLectura) TextoSecundario else AzulCorporativo,
    disabledLabelColor = AzulCorporativo,
    errorLabelColor = Error,
    focusedBorderColor = AzulCorporativo,
    unfocusedBorderColor = Color.Transparent,
    disabledBorderColor = Color.Transparent,
    errorBorderColor = Error,
    cursorColor = AzulCorporativo,
    errorCursorColor = Error,
    disabledTrailingIconColor = TextoPrincipal
)

/** Mensaje de error con ícono bajo un campo (retroalimentación visual de validación). */
@Composable
fun ErrorCampoAdmin(mensaje: String?, modifier: Modifier = Modifier) {
    if (mensaje == null) return
    Row(
        modifier = modifier.padding(start = 6.dp, top = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = Error, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = mensaje, fontSize = 12.sp, color = Error)
    }
}

/** Campo de texto estilo tarjeta blanca con etiqueta azul. Sirve para formularios y buscadores. */
@Composable
fun CampoAdmin(
    etiqueta: String,
    valor: String,
    onValorChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    error: String? = null,
    soloLectura: Boolean = false,
    lineas: Int = 1,
    teclado: KeyboardType = KeyboardType.Text
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = valor,
            onValueChange = onValorChange,
            readOnly = soloLectura,
            label = { Text(etiqueta) },
            placeholder = if (placeholder != null) {
                { Text(text = placeholder, color = TextoSecundario) }
            } else null,
            isError = error != null,
            singleLine = lineas == 1,
            minLines = lineas,
            keyboardOptions = KeyboardOptions(keyboardType = teclado),
            shape = RoundedCornerShape(16.dp),
            colors = coloresCampoAdmin(soloLectura),
            modifier = Modifier.fillMaxWidth()
        )
        ErrorCampoAdmin(error)
    }
}

/** Lista desplegable con la misma apariencia que CampoAdmin. */
@Composable
fun SelectorAdmin(
    etiqueta: String,
    seleccion: String,
    opciones: List<String>,
    onSeleccion: (String) -> Unit,
    modifier: Modifier = Modifier,
    textoVacio: String = "Seleccionar",
    error: String? = null
) {
    var abierto by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth()) {
        Box {
            OutlinedTextField(
                value = seleccion.ifEmpty { textoVacio },
                onValueChange = {},
                readOnly = true,
                enabled = false,
                label = { Text(etiqueta) },
                trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = "Abrir lista") },
                isError = error != null,
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = coloresCampoAdmin(false),
                modifier = Modifier.fillMaxWidth()
            )
            Box(modifier = Modifier.matchParentSize().clickable { abierto = true })
            DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                opciones.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(opcion) },
                        onClick = {
                            onSeleccion(opcion)
                            abierto = false
                        }
                    )
                }
            }
        }
        ErrorCampoAdmin(error)
    }
}
