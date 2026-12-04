package com.example.smartvolt.ui.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.smartvolt.model.navigation.DestinosSupervisor
import com.example.smartvolt.model.navigation.destinosInferioresSupervisor
import com.example.smartvolt.model.navigation.rutasConBarraSupervisor
import com.example.smartvolt.ui.components.marcaje.PantallaEscanerQr
import com.example.smartvolt.ui.components.navegacion.BarraNavegacionSmartVolt
import com.example.smartvolt.ui.components.navegacion.ItemNavegacion
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

private const val DURACION_TRANSICION_MS = 250

@Composable
fun SupervisorContainerView() {
    val navController = rememberNavController()
    val rutaActual = navController.currentBackStackEntryAsState().value?.destination?.route
    val items = remember {
        destinosInferioresSupervisor.map { ItemNavegacion(it.ruta, it.etiqueta, it.icono) }
    }

    /** Cambia de pestaña sin apilar pantallas. */
    fun irAPestana(ruta: String) {
        navController.navigate(ruta) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = false }
            launchSingleTop = true
            restoreState = false
        }
    }

    /** Abre una pantalla apilada (se cierra con "volver"). */
    fun abrir(ruta: String) {
        navController.navigate(ruta) { launchSingleTop = true }
    }

    val abrirEscaner = { abrir(DestinosSupervisor.EscanerQr.ruta) }
    val abrirDetalleTrabajador: (String) -> Unit = { id ->
        abrir(DestinosSupervisor.DetalleTrabajador.crearRuta(id))
    }
    var mostrarPerfil by rememberSaveable { mutableStateOf(false) }
    val abrirPerfil = { mostrarPerfil = true }
    val volver: () -> Unit = { navController.popBackStack() }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            // La barra se oculta con animación en las pantallas apiladas
            AnimatedVisibility(
                visible = rutaActual == null || rutaActual in rutasConBarraSupervisor,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut()
            ) {
                BarraNavegacionSmartVolt(
                    items = items,
                    rutaActual = rutaActual,
                    onNavegar = { irAPestana(it) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = DestinosSupervisor.Inferior.Inicio.ruta,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(tween(DURACION_TRANSICION_MS)) },
            exitTransition = { fadeOut(tween(DURACION_TRANSICION_MS)) }
        ) {
            // ---------- Pestañas ----------
            composable(DestinosSupervisor.Inferior.Inicio.ruta) {
                InicioSupervisorView(
                    onIrAAsistencia = { irAPestana(DestinosSupervisor.Inferior.Asistencia.ruta) },
                    onVerTodoElPersonal = { irAPestana(DestinosSupervisor.Inferior.Personal.ruta) },
                    onTrabajadorClick = abrirDetalleTrabajador,
                    onEscanearQr = abrirEscaner
                    // onMenuClick se conecta en el commit 9
                )
            }
            composable(DestinosSupervisor.Inferior.Personal.ruta) {
                PersonalView(
                    onTrabajadorClick = abrirDetalleTrabajador,
                    onEscanearQr = abrirEscaner
                )
            }
            composable(DestinosSupervisor.Inferior.Marcaje.ruta) {
                MarcajeView()                          // reutiliza la vista del trabajador
            }
            composable(DestinosSupervisor.Inferior.Asistencia.ruta) {
                AsistenciaSupervisorView(
                    onTrabajadorClick = abrirDetalleTrabajador,
                    onRevisionesPendientes = { abrir(DestinosSupervisor.RevisionesPendientes.ruta) },
                    onVerHistorial = { abrir(DestinosSupervisor.Historial.ruta) },
                    onEscanearQr = abrirEscaner
                )
            }
            composable(DestinosSupervisor.Inferior.Avisos.ruta) {
                NotificacionesView(
                    onEscanearQr = abrirEscaner
                    // onMenuClick se conecta en el commit 9
                )
            }

            // ---------- Pantallas apiladas ----------
            composable(
                route = DestinosSupervisor.DetalleTrabajador.ruta,
                arguments = listOf(
                    navArgument(DestinosSupervisor.DetalleTrabajador.ARG_ID) { type = NavType.StringType }
                )
            ) { entrada ->
                val id = entrada.arguments
                    ?.getString(DestinosSupervisor.DetalleTrabajador.ARG_ID)
                    .orEmpty()
                DetalleTrabajadorView(
                    trabajadorId = id,
                    onVolver = volver

                )
            }
            composable(DestinosSupervisor.RevisionesPendientes.ruta) {
                RevisionesPendientesView(
                    onVolver = volver,
                    onRevisarTrabajador = abrirDetalleTrabajador
                )
            }
            composable(DestinosSupervisor.Historial.ruta) {
                HistorialAsistenciaView(
                    onVolver = volver,
                    onTrabajadorClick = abrirDetalleTrabajador
                )
            }
            composable(DestinosSupervisor.EscanerQr.ruta) {
                PantallaEscanerQr(onVolver = volver)
            }
            composable(DestinosSupervisor.Inferior.Inicio.ruta) {
                InicioSupervisorView(
                    onIrAAsistencia = { irAPestana(DestinosSupervisor.Inferior.Asistencia.ruta) },
                    onVerTodoElPersonal = { irAPestana(DestinosSupervisor.Inferior.Personal.ruta) },
                    onTrabajadorClick = abrirDetalleTrabajador,
                    onMenuClick = abrirPerfil,
                    onEscanearQr = abrirEscaner
                )
            }
            composable(DestinosSupervisor.Inferior.Personal.ruta) {
                PersonalView(
                    onTrabajadorClick = abrirDetalleTrabajador,
                    onMenuClick = abrirPerfil,
                    onEscanearQr = abrirEscaner
                )
            }
            composable(DestinosSupervisor.Inferior.Asistencia.ruta) {
                AsistenciaSupervisorView(
                    onTrabajadorClick = abrirDetalleTrabajador,
                    onRevisionesPendientes = { abrir(DestinosSupervisor.RevisionesPendientes.ruta) },
                    onVerHistorial = { abrir(DestinosSupervisor.Historial.ruta) },
                    onMenuClick = abrirPerfil,
                    onEscanearQr = abrirEscaner
                )
            }
            composable(DestinosSupervisor.Inferior.Avisos.ruta) {
                NotificacionesView(
                    onMenuClick = abrirPerfil,
                    onEscanearQr = abrirEscaner
                )
            }
        }
    }
    if (mostrarPerfil) {
        PerfilSupervisorView(onVolver = { mostrarPerfil = false })
    }
}

