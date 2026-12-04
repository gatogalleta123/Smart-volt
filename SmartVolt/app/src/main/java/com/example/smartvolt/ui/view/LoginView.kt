package com.example.smartvolt.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.smartvolt.R
import com.example.smartvolt.model.local.preferences.PreferenciasSesion
import com.example.smartvolt.model.navigation.Destinos
import com.example.smartvolt.model.navigation.destinoInicial
import com.example.smartvolt.ui.theme.AmarilloPrincipal
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Borde
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.FondoError
import com.example.smartvolt.ui.theme.FondoInformacion
import com.example.smartvolt.ui.theme.Informacion
import com.example.smartvolt.ui.theme.SmartVoltGradients
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.SuperficieSecundaria
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.ui.theme.TextoSobreAmarillo
import com.example.smartvolt.ui.theme.TextoSobreAzul
import com.example.smartvolt.viewmodel.LoginViewModel
import com.example.smartvolt.viewmodel.fabricaViewModel

@Composable
fun LoginView(navController: NavController) {
    val contexto = LocalContext.current.applicationContext
    val viewModel: LoginViewModel = viewModel(
        factory = fabricaViewModel { LoginViewModel(preferencias = PreferenciasSesion(contexto)) }
    )
    val estado by viewModel.estado.collectAsState()

    var usuario by rememberSaveable { mutableStateOf("") }
    var pass by rememberSaveable { mutableStateOf("") }
    var mostrarAyudaContrasena by remember { mutableStateOf(false) }

    // Navega según el rol autenticado
    LaunchedEffect(estado.rolAutenticado) {
        val destino = estado.rolAutenticado?.destinoInicial() ?: return@LaunchedEffect
        viewModel.navegacionConsumida()
        navController.navigate(route = destino.ruta) {
            popUpTo(route = Destinos.Login.ruta) { inclusive = true }
        }
    }

    val coloresCampo = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Superficie,
        unfocusedContainerColor = Superficie,
        disabledContainerColor = Superficie,
        errorContainerColor = Superficie,
        focusedTextColor = TextoPrincipal,
        unfocusedTextColor = TextoPrincipal,
        errorTextColor = TextoPrincipal,
        focusedLabelColor = AzulCorporativo,
        unfocusedLabelColor = TextoSecundario,
        errorLabelColor = Error,
        focusedLeadingIconColor = AzulCorporativo,
        unfocusedLeadingIconColor = TextoSecundario,
        errorLeadingIconColor = Error,
        cursorColor = AzulCorporativo,
        errorCursorColor = Error,
        focusedBorderColor = AmarilloPrincipal,
        unfocusedBorderColor = Borde,
        errorBorderColor = Error
    )
    val estiloTexto = TextStyle(color = TextoPrincipal, fontSize = 16.sp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = SmartVoltGradients.LoginBackground)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.smartvoltlogo5),
            contentDescription = "Logo de SmartVolt",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .width(280.dp)
                .height(76.dp)
        )
        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "Portal SmartVolt",
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = TextoSobreAzul
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Correo electrónico",
            color = TextoSobreAzul,
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = usuario,
            onValueChange = {
                usuario = it
                viewModel.limpiarErrorCorreo()
            },
            leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null) },
            singleLine = true,
            isError = estado.correoInvalido,
            enabled = !estado.cargando,
            textStyle = estiloTexto,
            shape = RoundedCornerShape(12.dp),
            colors = coloresCampo,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Contraseña",
            color = TextoSobreAzul,
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = pass,
            onValueChange = {
                pass = it
                viewModel.limpiarErrorPass()
            },
            leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
            singleLine = true,
            isError = estado.passInvalida,
            enabled = !estado.cargando,
            textStyle = estiloTexto,
            shape = RoundedCornerShape(12.dp),
            colors = coloresCampo,
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation()
        )
        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { viewModel.iniciarSesion(usuario, pass) },
            enabled = !estado.cargando,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = AmarilloPrincipal,
                contentColor = TextoSobreAmarillo
            )
        ) {
            if (estado.cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = TextoSobreAmarillo,
                    strokeWidth = 2.dp
                )
            } else {
                Text(text = "Iniciar Sesión", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        TextButton(onClick = { mostrarAyudaContrasena = true }) {
            Text(
                text = "¿Olvidaste tu contraseña?",
                color = AmarilloPrincipal,
                fontSize = 12.sp
            )
        }
    }

    if (estado.mensajes.isNotEmpty()) {
        AlertaLogin(
            titulo = "No pudimos iniciar sesión",
            mensajes = estado.mensajes,
            icono = Icons.Outlined.ErrorOutline,
            colorIcono = Error,
            fondoIcono = FondoError,
            textoBoton = "Entendido",
            onCerrar = viewModel::cerrarErrores
        )
    }

    if (mostrarAyudaContrasena) {
        AlertaLogin(
            titulo = "Cambio de contraseña",
            mensajes = listOf("Para cambiar tu contraseña debes contactar a un administrador."),
            icono = Icons.Outlined.Info,
            colorIcono = Informacion,
            fondoIcono = FondoInformacion,
            textoBoton = "Entendido",
            onCerrar = { mostrarAyudaContrasena = false }
        )
    }
}

// AlertaLogin(...) se mantiene sin cambios debajo de esta línea
/**
 * Alerta reutilizable con el estilo del mockup: tarjeta blanca, ícono sobre
 * círculo de color suave, panel de mensajes y botón amarillo tipo píldora.
 */
@Composable
fun AlertaLogin(
    titulo: String,
    mensajes: List<String>,
    icono: ImageVector,
    colorIcono: Color,
    fondoIcono: Color,
    textoBoton: String,
    onCerrar: () -> Unit
) {
    Dialog(
        onDismissRequest = onCerrar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Superficie)
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(fondoIcono),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = titulo,
                    tint = colorIcono,
                    modifier = Modifier.size(34.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = titulo,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SuperficieSecundaria)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                mensajes.forEach { mensaje ->
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(colorIcono)
                        )
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(
                            text = mensaje,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = TextoPrincipal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onCerrar,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmarilloPrincipal,
                    contentColor = TextoSobreAmarillo
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = textoBoton, fontWeight = FontWeight.Bold)
            }
        }
    }
}