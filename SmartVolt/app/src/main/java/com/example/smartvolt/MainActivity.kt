package com.example.smartvolt

import com.example.smartvolt.ui.view.SupervisorContainerView
import com.example.smartvolt.model.local.temporal.FotoTemporalStorage
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.smartvolt.model.navigation.Destinos
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.view.LoginView
import com.example.smartvolt.ui.view.MainContainerView
import com.example.smartvolt.ui.view.SplashScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState )
        // La foto temporal no sobrevive al cierre de la app: se limpia en cada arranque nuevo
        if (savedInstanceState == null) {
            FotoTemporalStorage.limpiarTodo(applicationContext)
        }
        enableEdgeToEdge()
        setContent {
            SmartVoltTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = Destinos.Inicio.ruta
                    ) {
                        composable(route = Destinos.Inicio.ruta) {
                            SplashScreen(navController = navController)
                        }
                        composable(route = Destinos.Login.ruta) {
                            LoginView(navController)
                        }
                        composable (route = Destinos.Home.ruta) {
                            MainContainerView()
                        }
                        composable(route = Destinos.HomeSupervisor.ruta) {
                            SupervisorContainerView()
                        }
                    }
                }
            }
        }
    }
}