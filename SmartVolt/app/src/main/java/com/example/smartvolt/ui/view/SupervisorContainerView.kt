package com.example.smartvolt.ui.view

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.smartvolt.model.navigation.DestinosSupervisor
import com.example.smartvolt.model.navigation.destinosInferioresSupervisor
import com.example.smartvolt.ui.components.marcaje.PantallaEscanerQr
import com.example.smartvolt.ui.components.navegacion.BarraNavegacionSmartVolt
import com.example.smartvolt.ui.components.navegacion.ItemNavegacion
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.TextoPrincipal

private const val DURACION_TRANSICION_MS = 250

@Composable
fun SupervisorContainerView() {
    val navController = rememberNavController()
    val rutaActual = navController.currentBackStackEntryAsState().value?.destination?.route
    val items = remember {
        destinosInferioresSupervisor.map { ItemNavegacion(it.ruta, it.etiqueta, it.icono) }
    }

    fun irAPestana(ruta: String) {
        navController.navigate(ruta) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = false }
            launchSingleTop = true
            restoreState = false
        }
    }

    val abrirEscaner = {
        navController.navigate(DestinosSupervisor.EscanerQr.ruta) { launchSingleTop = true }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            BarraNavegacionSmartVolt(
                items = items,
                rutaActual = rutaActual,
                onNavegar = { irAPestana(it) }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = DestinosSupervisor.Inferior.Inicio.ruta,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(tween(DURACION_TRANSICION_MS)) },
            exitTransition = { fadeOut(tween(DURACION_TRANSICION_MS)) }
        ) {
            composable(DestinosSupervisor.Inferior.Inicio.ruta) {
                InicioSupervisorView(
                    onIrAAsistencia = { irAPestana(DestinosSupervisor.Inferior.Asistencia.ruta) },
                    onVerTodoElPersonal = { irAPestana(DestinosSupervisor.Inferior.Personal.ruta) },
                    onEscanearQr = { abrirEscaner() }
                    // onTrabajadorClick y onMenuClick se conectan en los commits 5 y 9
                )
            }
            composable(DestinosSupervisor.Inferior.Personal.ruta) {
                PantallaPendiente("Personal")          // commit 5
            }
            composable(DestinosSupervisor.Inferior.Marcaje.ruta) {
                MarcajeView()                          // reutiliza la vista del trabajador
            }
            composable(DestinosSupervisor.Inferior.Asistencia.ruta) {
                PantallaPendiente("Asistencia")        // commit 6
            }
            composable(DestinosSupervisor.Inferior.Avisos.ruta) {
                PantallaPendiente("Avisos")            // commit 8
            }
            composable(DestinosSupervisor.EscanerQr.ruta) {
                PantallaEscanerQr(onVolver = { navController.popBackStack() })
            }
        }
    }
}

/** Placeholder temporal mientras se construyen las demás pantallas. */
@Composable
private fun PantallaPendiente(titulo: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPrincipal),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "$titulo: próximamente", color = TextoPrincipal)
    }
}