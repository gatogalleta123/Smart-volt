package com.example.smartvolt.ui.components.filtros

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario

/** Campo redondeado con lupa y botón para limpiar el texto. */
@Composable
fun CampoBusqueda(
    valor: String,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Buscar por nombre"
) {
    val focusManager = LocalFocusManager.current

    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        singleLine = true,
        placeholder = { Text(text = placeholder, color = TextoSecundario) },
        leadingIcon = {
            Icon(imageVector = Icons.Filled.Search, contentDescription = null, tint = TextoSecundario)
        },
        trailingIcon = if (valor.isNotEmpty()) {
            {
                IconButton(onClick = { onCambio("") }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Limpiar búsqueda",
                        tint = TextoSecundario
                    )
                }
            }
        } else null,
        textStyle = TextStyle(color = TextoPrincipal, fontSize = 16.sp),
        shape = RoundedCornerShape(28.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Superficie,
            unfocusedContainerColor = Superficie,
            focusedBorderColor = AzulCorporativo,
            unfocusedBorderColor = Color.Transparent,
            cursorColor = AzulCorporativo
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFEDF3FA)
@Composable
fun CampoBusquedaPreview() {
    SmartVoltTheme(dynamicColor = false) {
        CampoBusqueda(valor = "", onCambio = {}, modifier = Modifier.padding(16.dp))
    }
}