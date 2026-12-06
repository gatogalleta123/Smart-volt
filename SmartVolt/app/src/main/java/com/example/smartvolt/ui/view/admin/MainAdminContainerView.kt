package com.example.smartvolt.ui.view.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.smartvolt.model.domain.datosOrNull
import com.example.smartvolt.model.navigation.DestinosAdmin
import com.example.smartvolt.model.navigation.destinosAdminInferiores
import com.example.smartvolt.model.navigation.pestanaDeRuta
import com.example.smartvolt.ui.components.encabezados.HeaderSmartVoltAdmin
import com.example.smartvolt.ui.theme.AmarilloPrincipal
import com.example.smartvolt.ui.theme.AzulRey
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSobreAmarillo
import com.example.smartvolt.viewmodel.AdminPerfilViewModel
import com.example.smartvolt.viewmodel.AdminSolicitudesViewModel

private fun NavBackStackEntry.argumento(nombre: String): String? = arguments?.getString(nombre)

/**
 * Contenedor del rol Administrador: encabezado azul (sin "Escanear QR"), barra inferior con
 * contador de solicitudes y NavHost interno. Equivale a MainContainerView del trabajador.
 */
@Composable
fun MainAdminContainerView(onCerrarSesion: () -> Unit) {
    val nav = rememberNavController()
    val rutaActual = nav.currentBackStackEntryAsState().value?.destination?.route
    val pestanaActual = pestanaDeRuta(rutaActual)

    val perfilVm: AdminPerfilViewModel = viewModel()
    val solicitudesVm: AdminSolicitudesViewModel = viewModel()
    val perfil = perfilVm.perfil.collectAsState().value.datosOrNull()
    val pendientes by solicitudesVm.pendientes.collectAsState()

    fun irAPestana(destino: DestinosAdmin.Inferior) {
        nav.navigate(destino.ruta) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = false }
            launchSingleTop = true
            restoreState = false
        }
    }

    fun ir(ruta: String) = nav.navigate(ruta) { launchSingleTop = true }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            NavigationBar(containerColor = Superficie) {
                destinosAdminInferiores.forEach { destino ->
                    NavigationBarItem(
                        selected = pestanaActual == destino,
                        onClick = { if (rutaActual != destino.ruta) irAPestana(destino) },
                        label = { Text(text = destino.etiqueta, fontSize = 10.sp) },
                        icon = {
                            if (destino == DestinosAdmin.Inferior.Solicitudes && pendientes > 0) {
                                BadgedBox(badge = {
                                    Badge(containerColor = AmarilloPrincipal, contentColor = TextoSobreAmarillo) {
                                        Text(pendientes.toString())
                                    }
                                }) { Icon(imageVector = destino.icono, contentDescription = destino.etiqueta) }
                            } else {
                                Icon(imageVector = destino.icono, contentDescription = destino.etiqueta)
                            }
                        },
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
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).background(FondoPrincipal)) {
            Column(modifier = Modifier.fillMaxWidth().background(AzulRey).statusBarsPadding()) {
                HeaderSmartVoltAdmin(
                    nombreUsuario = perfil?.nombreCompleto ?: "Administrador",
                    cargoUsuario = perfil?.cargo ?: "Administrador de Obra",
                    onPerfilClick = { if (pestanaActual != DestinosAdmin.Inferior.Perfil) irAPestana(DestinosAdmin.Inferior.Perfil) },
                )
            }

            NavHost(
                navController = nav,
                startDestination = DestinosAdmin.Inferior.Inicio.ruta,
                modifier = Modifier.weight(1f)
            ) {
                composable(DestinosAdmin.Inferior.Inicio.ruta) {
                    InicioAdminView(
                        onVerSolicitudes = { irAPestana(DestinosAdmin.Inferior.Solicitudes) },
                        onEnviarAviso = { ir(DestinosAdmin.EnviarAviso.ruta) },
                        onVerAsistencia = { irAPestana(DestinosAdmin.Inferior.Asistencia) }
                    )
                }
                composable(DestinosAdmin.Inferior.Asistencia.ruta) {
                    AsistenciaAdminView(
                        onVerTrabajador = { ir(DestinosAdmin.DetalleTrabajador.conId(it)) },
                        onVerFaenas = { ir(DestinosAdmin.Faenas.ruta) },
                        onVerHorasExtra = { ir(DestinosAdmin.HorasExtra.ruta) }
                    )
                }
                composable(
                    DestinosAdmin.DetalleTrabajador.ruta,
                    arguments = listOf(navArgument("id") { type = NavType.StringType })
                ) { entrada ->
                    DetalleTrabajadorAdminView(
                        idTrabajador = entrada.argumento("id").orEmpty(),
                        onVolver = { nav.popBackStack() },
                        onVerMarca = { ir(DestinosAdmin.UbicacionMarca.conId(it)) },
                        onVerHistorial = { ir(DestinosAdmin.HistorialMarcas.conId(it)) }
                    )
                }
                composable(
                    DestinosAdmin.HistorialMarcas.ruta,
                    arguments = listOf(navArgument("id") { type = NavType.StringType })
                ) { entrada -> HistorialMarcasAdminView(entrada.argumento("id").orEmpty()) }
                composable(
                    DestinosAdmin.UbicacionMarca.ruta,
                    arguments = listOf(navArgument("id") { type = NavType.StringType })
                ) { entrada ->
                    UbicacionMarcaAdminView(
                        idMarca = entrada.argumento("id").orEmpty(),
                        onVerFaenas = { ir(DestinosAdmin.Faenas.ruta) }
                    )
                }
                composable(DestinosAdmin.HorasExtra.ruta) {
                    HorasExtraAdminView(onVerFaenas = { ir(DestinosAdmin.Faenas.ruta) })
                }

                composable(DestinosAdmin.Inferior.Solicitudes.ruta) {
                    SolicitudesAdminView(viewModel = solicitudesVm)
                }

                composable(DestinosAdmin.Inferior.Gestion.ruta) {
                    GestionAdminView(
                        idAdmin = perfil?.idAdmin.orEmpty(),
                        onUsuarios = { ir(DestinosAdmin.Usuarios.ruta) },
                        onFaenas = { ir(DestinosAdmin.Faenas.ruta) },
                        onRemuneraciones = { ir(DestinosAdmin.Remuneraciones.ruta) },
                        onAvisos = { ir(DestinosAdmin.Avisos.ruta) }
                    )
                }
                composable(DestinosAdmin.Usuarios.ruta) {
                    UsuariosAdminView(
                        onAgregar = { ir(DestinosAdmin.FormUsuario.nuevo()) },
                        onEditar = { ir(DestinosAdmin.FormUsuario.editar(it)) }
                    )
                }
                composable(
                    DestinosAdmin.FormUsuario.ruta,
                    arguments = listOf(navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null })
                ) { entrada ->
                    UsuarioFormAdminView(idUsuario = entrada.argumento("id"), onVolver = { nav.popBackStack() })
                }
                composable(DestinosAdmin.Faenas.ruta) {
                    FaenasAdminView(
                        onNueva = { ir(DestinosAdmin.FormFaena.nueva()) },
                        onEditar = { ir(DestinosAdmin.FormFaena.editar(it)) }
                    )
                }
                composable(
                    DestinosAdmin.FormFaena.ruta,
                    arguments = listOf(navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null })
                ) { entrada ->
                    FaenaFormAdminView(idFaena = entrada.argumento("id"), onVolver = { nav.popBackStack() })
                }
                composable(DestinosAdmin.Remuneraciones.ruta) { RemuneracionesAdminView() }
                composable(DestinosAdmin.Avisos.ruta) {
                    AvisosAdminView(onEnviar = { ir(DestinosAdmin.EnviarAviso.ruta) })
                }
                composable(DestinosAdmin.EnviarAviso.ruta) {
                    EnviarAvisoAdminView(onVolver = { nav.popBackStack() })
                }

                composable(DestinosAdmin.Inferior.Perfil.ruta) {
                    PerfilAdminView(viewModel = perfilVm, onCerrarSesion = onCerrarSesion)
                }
            }
        }
    }
}
