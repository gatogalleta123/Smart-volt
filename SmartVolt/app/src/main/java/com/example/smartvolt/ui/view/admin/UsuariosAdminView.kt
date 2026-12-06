package com.example.smartvolt.ui.view.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvolt.model.domain.FiltroUsuario
import com.example.smartvolt.model.domain.OpcionesAdmin
import com.example.smartvolt.model.domain.datosOrNull
import com.example.smartvolt.model.domain.RolUsuario
import com.example.smartvolt.ui.components.admin.AlertaMensajeAdmin
import com.example.smartvolt.ui.components.admin.BotonAdmin
import com.example.smartvolt.ui.components.admin.CampoAdmin
import com.example.smartvolt.ui.components.admin.ContenidoConEstado
import com.example.smartvolt.ui.components.admin.DialogoAdmin
import com.example.smartvolt.ui.components.admin.EncabezadoPantallaAdmin
import com.example.smartvolt.ui.components.admin.EstiloBotonAdmin
import com.example.smartvolt.ui.components.admin.FiltroPildorasAdmin
import com.example.smartvolt.ui.components.admin.ItemUsuarioAdmin
import com.example.smartvolt.ui.components.admin.SelectorAdmin
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.viewmodel.AdminUsuariosViewModel

@Composable
fun UsuariosAdminView(
    onAgregar: () -> Unit,
    onEditar: (String) -> Unit,
    viewModel: AdminUsuariosViewModel = viewModel()
) {
    val estado by viewModel.usuarios.collectAsState()
    val filtro by viewModel.filtro.collectAsState()
    val busqueda by viewModel.busqueda.collectAsState()
    val visibles by viewModel.visibles.collectAsState()

    LaunchedEffect(Unit) { viewModel.cargar() }

    Column(modifier = Modifier.fillMaxSize().background(FondoPrincipal)) {
        EncabezadoPantallaAdmin("Usuarios", icono = Icons.Outlined.Group)
        ContenidoConEstado(
            estado = estado,
            recurso = "usuarios",
            vacioTitulo = "No hay usuarios registrados",
            vacioMensaje = "Agrega usuarios desde Gestión.",
            onReintentar = viewModel::cargar,
            modifier = Modifier.weight(1f),
            vacioAccion = { BotonAdmin("+ Agregar usuario", onAgregar) }
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { BotonAdmin("+ Agregar usuario", onAgregar, estilo = EstiloBotonAdmin.AZUL) }
                item {
                    CampoAdmin("Buscar por nombre", busqueda, viewModel::cambiarBusqueda, placeholder = "Buscar usuario…")
                }
                item {
                    FiltroPildorasAdmin(FiltroUsuario.entries, filtro, { it.etiqueta }, viewModel::cambiarFiltro)
                }
                if (visibles.isEmpty()) {
                    item { Text("Sin resultados para este filtro.", fontSize = 14.sp, color = TextoSecundario) }
                }
                items(visibles, key = { it.id }) { u -> ItemUsuarioAdmin(u, onEditar = { onEditar(u.id) }) }
                item { Text("La desactivación conserva el historial de asistencia.", fontSize = 13.sp, color = TextoSecundario) }
            }
        }
    }
}

/** Formulario único para "Agregar usuario" (idUsuario == null) y "Editar usuario". */
@Composable
fun UsuarioFormAdminView(
    idUsuario: String?,
    onVolver: () -> Unit,
    viewModel: AdminUsuariosViewModel = viewModel()
) {
    val estado by viewModel.estadoFormulario.collectAsState()
    val form by viewModel.formulario.collectAsState()
    val errores by viewModel.errores.collectAsState()
    val faenas by viewModel.faenas.collectAsState()
    val guardando by viewModel.guardando.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    var confirmarDesactivar by remember { mutableStateOf(false) }
    val edicion = idUsuario != null

    LaunchedEffect(idUsuario) { viewModel.prepararFormulario(idUsuario) }
    AlertaMensajeAdmin(mensaje, viewModel::descartarMensaje)

    if (confirmarDesactivar) {
        val nombre = estado.datosOrNull().orEmpty()
        DialogoAdmin(
            icono = Icons.Outlined.Person,
            titulo = "Desactivar usuario",
            mensaje = "$nombre dejará de tener acceso. Su historial de asistencia se conservará.",
            textoPrimario = "Desactivar usuario",
            onPrimario = { confirmarDesactivar = false; viewModel.desactivar(onVolver) },
            onCerrar = { confirmarDesactivar = false },
            textoSecundario = "Cancelar"
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(FondoPrincipal)) {
        EncabezadoPantallaAdmin(
            titulo = if (edicion) "Editar usuario" else "Agregar usuario",
            subtitulo = if (edicion) "Los datos de identidad se mantienen en solo lectura."
            else "Completa los datos para asignar un usuario a la faena.",
            onVolver = onVolver
        )
        ContenidoConEstado(
            estado = estado,
            recurso = if (edicion) "editar usuario" else "formulario",
            vacioTitulo = "No se encontró el usuario",
            vacioMensaje = "Vuelve a la lista e inténtalo otra vez.",
            onReintentar = { viewModel.prepararFormulario(idUsuario) },
            modifier = Modifier.weight(1f)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CampoAdmin("Nombre", form.nombre, { viewModel.actualizarFormulario(form.copy(nombre = it)) },
                    placeholder = "Nombre y apellido", error = errores.nombre)
                CampoAdmin("RUT", form.rut, { viewModel.actualizarFormulario(form.copy(rut = it)) },
                    placeholder = "11.111.111-1 (ficticio)", error = errores.rut, soloLectura = edicion)
                CampoAdmin("Correo", form.correo, { viewModel.actualizarFormulario(form.copy(correo = it)) },
                    placeholder = "nombre@example.com", error = errores.correo, soloLectura = edicion)
                SelectorAdmin("Cargo", form.cargo, OpcionesAdmin.CARGOS,
                    { viewModel.actualizarFormulario(form.copy(cargo = it)) }, textoVacio = "Seleccionar cargo", error = errores.cargo)
                SelectorAdmin("Faena", form.faena, faenas,
                    { viewModel.actualizarFormulario(form.copy(faena = it)) }, textoVacio = "Seleccionar faena", error = errores.faena)
                SelectorAdmin("Rol", form.rol?.etiqueta.orEmpty(), RolUsuario.entries.map { it.etiqueta },
                    { viewModel.actualizarFormulario(form.copy(rol = RolUsuario.desdeEtiqueta(it))) },
                    textoVacio = "Seleccionar rol", error = errores.rol)

                BotonAdmin(
                    texto = if (edicion) "Guardar cambios" else "Crear usuario",
                    onClick = { viewModel.guardar(onVolver) },
                    habilitado = !guardando
                )
                if (edicion) {
                    BotonAdmin("Desactivar usuario", { confirmarDesactivar = true }, estilo = EstiloBotonAdmin.CONTORNO_ROJO)
                } else {
                    Text("RUT y correo quedan bloqueados después de crear el usuario.", fontSize = 13.sp, color = TextoSecundario)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
