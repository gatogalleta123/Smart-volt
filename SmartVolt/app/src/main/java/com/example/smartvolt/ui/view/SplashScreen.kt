package com.example.smartvolt.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.smartvolt.model.navigation.Destinos
import com.example.smartvolt.R
import com.example.smartvolt.ui.theme.SmartVoltGradients
import com.example.smartvolt.ui.theme.TextoSobreAzul
import kotlinx.coroutines.delay
import androidx.compose.ui.platform.LocalContext
import com.example.smartvolt.model.local.preferences.PreferenciasSesion
import com.example.smartvolt.model.navigation.destinoInicial
import com.example.smartvolt.model.remote.SesionAutenticada
import kotlinx.coroutines.flow.first

@Composable
fun SplashScreen(navController: NavController) {
    val contexto = LocalContext.current.applicationContext

    // Tras 3 s: si hay sesión guardada entra directo a su pantalla; si no, va al Login
    LaunchedEffect(key1 = true) {
        delay(3000)
        val sesion = PreferenciasSesion(contexto).sesion.first()
        SesionAutenticada.actual = sesion
        val destino = sesion?.rol?.destinoInicial() ?: Destinos.Login
        navController.navigate(route = destino.ruta) {
            popUpTo(route = Destinos.Inicio.ruta) { inclusive = true }
        }
    }

    // Diseño del Splash basado en el mockup y la estructura de la clase
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = SmartVoltGradients.LoginBackground), // Color corporativo del proyecto
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.smartvoltlogo5),
                contentDescription = "Logo de SmartVolt",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
            )
            Spacer(modifier = Modifier.height(72.dp))
            Text(
                text = "Bienvenido a SmartVolt",
                fontSize = 24.sp,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center,
                color = TextoSobreAzul
            )
            Spacer(modifier = Modifier.height(72.dp))
            Text(
                text = "~Tu control de\nasistencia preferido~",
                fontSize = 12.sp,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center,
                color = TextoSobreAzul.copy(alpha = 0.8f)
            )
            // El mockup no muestra indicador de carga. Si lo quieren, descomenten:
            Spacer(modifier = Modifier.height(32.dp))
            CircularProgressIndicator(color = TextoSobreAzul)
        }
    }
}