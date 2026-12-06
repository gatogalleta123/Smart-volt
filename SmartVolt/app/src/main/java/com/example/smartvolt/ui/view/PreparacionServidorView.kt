package com.example.smartvolt.ui.view

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.smartvolt.R
import com.example.smartvolt.model.local.preferences.PreferenciasSesion
import com.example.smartvolt.model.navigation.Destinos
import com.example.smartvolt.ui.theme.AmarilloPrincipal
import com.example.smartvolt.ui.theme.AzulCeleste
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.FondoError
import com.example.smartvolt.ui.theme.SmartVoltGradients
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSobreAzul
import com.example.smartvolt.ui.theme.TextoSobreAmarillo
import com.example.smartvolt.viewmodel.FasePreparacion
import com.example.smartvolt.viewmodel.PreparacionServidorViewModel
import com.example.smartvolt.viewmodel.fabricaViewModel

@Composable
fun PreparacionServidorView(navController: NavController) {
    val contexto = LocalContext.current.applicationContext
    val viewModel: PreparacionServidorViewModel = viewModel(
        factory = fabricaViewModel {
            PreparacionServidorViewModel(preferencias = PreferenciasSesion(contexto))
        }
    )
    val estado by viewModel.estado.collectAsState()

    LaunchedEffect(estado.destino) {
        val destino = estado.destino ?: return@LaunchedEffect
        viewModel.navegacionConsumida()
        navController.navigate(destino) {
            popUpTo(Destinos.Inicio.ruta) { inclusive = true }
            launchSingleTop = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SmartVoltGradients.LoginBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.smartvoltlogo5),
            contentDescription = "Logo de SmartVolt",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
        )

        Spacer(modifier = Modifier.height(48.dp))

        if (estado.cargando) {
            CircularProgressIndicator(
                modifier = Modifier.size(42.dp),
                color = AzulCeleste,
                strokeWidth = 3.dp
            )
        } else {
            Icon(
                imageVector = if (estado.fase == FasePreparacion.ERROR) {
                    Icons.Outlined.ErrorOutline
                } else {
                    Icons.Outlined.CheckCircle
                },
                contentDescription = null,
                tint = if (estado.fase == FasePreparacion.ERROR) Error else AzulCeleste,
                modifier = Modifier.size(42.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Preparando SmartVolt",
            color = TextoSobreAzul,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = estado.mensaje,
            color = TextoSobreAzul.copy(alpha = 0.86f),
            fontSize = 15.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(28.dp))

        TarjetaEstadoServidor(
            estado = estado.estadoServidor,
            esError = estado.fase == FasePreparacion.ERROR
        )

        if (estado.fase == FasePreparacion.DEMORA_PROLONGADA ||
            estado.fase == FasePreparacion.ERROR
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = viewModel::reintentar,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmarilloPrincipal,
                    contentColor = TextoSobreAmarillo
                )
            ) {
                Text("Reintentar comprobación", fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = if (estado.fase == FasePreparacion.ERROR) {
                "Comprueba tu conexión e inténtalo nuevamente."
            } else {
                "Gracias por esperar. Puedes mantener esta pantalla abierta."
            },
            color = TextoSobreAzul.copy(alpha = 0.72f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TarjetaEstadoServidor(estado: String, esError: Boolean) {
    val colorIndicador = if (esError) Error else AzulCeleste
    val fondoIndicador = if (esError) FondoError else AzulCeleste.copy(alpha = 0.14f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Superficie.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Superficie.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (esError) Icons.Outlined.ErrorOutline else Icons.Outlined.Cloud,
                    contentDescription = null,
                    tint = colorIndicador,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Estado del servidor",
                    color = TextoSobreAzul,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = CircleShape,
                    color = fondoIndicador
                ) {
                    Text(
                        text = estado,
                        color = if (esError) Error else AmarilloPrincipal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (esError) {
                    "Revisaremos el estado del servicio cuando vuelvas a intentarlo."
                } else {
                    "La aplicación estará disponible cuando el servicio responda correctamente."
                },
                color = TextoSobreAzul.copy(alpha = 0.82f),
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }
    }
}
