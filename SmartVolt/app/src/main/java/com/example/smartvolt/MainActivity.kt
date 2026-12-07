package com.example.smartvolt

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.smartvolt.model.local.temporal.FotoTemporalStorage
import com.example.smartvolt.model.navigation.Destinos
import com.example.smartvolt.model.remote.GestorSesion
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.view.LoginView
import com.example.smartvolt.ui.view.admin.MainAdminContainerView
import com.example.smartvolt.ui.view.MainContainerView
import com.example.smartvolt.ui.view.PreparacionServidorView
import com.example.smartvolt.ui.view.SupervisorContainerView
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La foto temporal no sobrevive al cierre de la app: se limpia en cada arranque nuevo
        if (savedInstanceState == null) {
            FotoTemporalStorage.limpiarTodo(applicationContext)
        }
        enableEdgeToEdge()
        setContent {
            SmartVoltTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    val scope = rememberCoroutineScope()
                    val contexto = LocalContext.current

                    // Vuelve al Login limpiando todo el historial de navegación
                    val irALogin: () -> Unit = {
                        if (navController.currentDestination?.route != Destinos.Login.ruta) {
                            navController.navigate(Destinos.Login.ruta) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        }
                    }

                    // Cierre voluntario: borra la sesión local y revoca el refresh token en el servidor
                    val cerrarSesion: () -> Unit = {
                        scope.launch {
                            GestorSesion.cerrarSesion()
                            irALogin()
                        }
                    }

                    // El servidor rechazó el refresh token (vencido, revocado o cuenta desactivada)
                    LaunchedEffect(Unit) {
                        GestorSesion.sesionExpirada.collect {
                            Toast.makeText(
                                contexto,
                                "Tu sesión expiró. Inicia sesión nuevamente.",
                                Toast.LENGTH_LONG
                            ).show()
                            irALogin()
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = Destinos.Inicio.ruta
                    ) {
                        composable(route = Destinos.Inicio.ruta) {
                            PreparacionServidorView(navController = navController)
                        }
                        composable(route = Destinos.Login.ruta) {
                            LoginView(navController)
                        }
                        composable(route = Destinos.Home.ruta) {
                            MainContainerView(onCerrarSesion = cerrarSesion)
                        }
                        composable(route = Destinos.HomeSupervisor.ruta) {
                            SupervisorContainerView(onCerrarSesion = cerrarSesion)
                        }
                        composable(route = Destinos.HomeAdmin.ruta) {
                            MainAdminContainerView(onCerrarSesion = cerrarSesion)
                        }
                    }
                }
            }
        }
    }
}