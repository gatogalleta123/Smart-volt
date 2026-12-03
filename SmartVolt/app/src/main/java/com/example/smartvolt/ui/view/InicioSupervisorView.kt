package com.example.smartvolt.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvolt.model.domain.ResumenAsistencia
import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import com.example.smartvolt.ui.components.botones.BotonRegistrarAsistencia
import com.example.smartvolt.ui.components.comunes.CargandoIndicador
import com.example.smartvolt.ui.components.comunes.ErrorReintentar
import com.example.smartvolt.ui.components.conexion.FaenaActualCard
import com.example.smartvolt.ui.components.encabezados.HeaderSupervisor
import com.example.smartvolt.ui.components.encabezados.TituloSeccion
import com.example.smartvolt.ui.components.personal.BadgeHora
import com.example.smartvolt.ui.components.personal.FilaTrabajador
import com.example.smartvolt.ui.components.personal.TarjetaPersonalEnObra
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.AzulRey
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.Exito
import com.example.smartvolt.ui.theme.FondoError
import com.example.smartvolt.ui.theme.FondoExito
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.ui.theme.TextoSobreAzul
import com.example.smartvolt.viewmodel.InicioSupervisorUiState
import com.example.smartvolt.viewmodel.InicioSupervisorViewModel
import com.example.smartvolt.viewmodel.fabricaViewModel

private const val MAX_USUARIOS_EN_INICIO = 5

/** Versión con estado: obtiene los datos del ViewModel (que depende de interfaces). */
@Composable
fun InicioSupervisorView(
    onIrAAsistencia: () -> Unit = {},
    onVerTodoElPersonal: () -> Unit = {},
    onTrabajadorClick: (String) -> Unit = {},
    onMenuClick: () -> Unit = {},
    onEscanearQr: () -> Unit = {},
    viewModel: InicioSupervisorViewModel = viewModel(
        factory = fabricaViewModel { InicioSupervisorViewModel() }
    )
) {
    val estado by viewModel.estado.collectAsState()

    InicioSupervisorContent(
        estado = estado,
        onIrAAsistencia = onIrAAsistencia,
        onVerTodoElPersonal = onVerTodoElPersonal,
        onTrabajadorClick = onTrabajadorClick,
        onMenuClick = onMenuClick,
        onEscanearQr = onEscanearQr,
        onGuardarRegistro = viewModel::guardarRegistro,
        onReintentar = viewModel::cargar,
        onCerrarAvisoGuardado = viewModel::cerrarAvisoGuardado,
        onCerrarErrorAlGuardar = viewModel::cerrarErrorAlGuardar
    )
}

/** Versión sin ViewModel: solo recibe estado y eventos. Es la que se previsualiza. */
@Composable
fun InicioSupervisorContent(
    estado: InicioSupervisorUiState,
    onIrAAsistencia: () -> Unit,
    onVerTodoElPersonal: () -> Unit,
    onTrabajadorClick: (String) -> Unit,
    onMenuClick: () -> Unit,
    onEscanearQr: () -> Unit,
    onGuardarRegistro: () -> Unit,
    onReintentar: () -> Unit,
    onCerrarAvisoGuardado: () -> Unit,
    onCerrarErrorAlGuardar: () -> Unit
) {
    val supervisor = estado.supervisor
    val resumen = estado.resumen

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPrincipal)
    ) {
        // Encabezado y acción principal
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AzulRey)
                .statusBarsPadding()
                .padding(bottom = 24.dp)
        ) {
            HeaderSupervisor(
                nombre = supervisor?.nombre?.substringBefore(" ") ?: "Supervisor",
                onMenuClick = onMenuClick,
                onQrClick = onEscanearQr
            )
            BotonRegistrarAsistencia(
                texto = "Ir a asistencia",
                onClick = onIrAAsistencia,
                icono = Icons.Outlined.LocalShipping,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        when {
            estado.cargando && resumen == null ->
                CargandoIndicador(modifier = Modifier.fillMaxSize())

            resumen == null || supervisor == null ->
                ErrorReintentar(
                    mensaje = estado.error ?: "No se pudieron cargar los datos",
                    onReintentar = onReintentar,
                    modifier = Modifier.fillMaxSize()
                )

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TituloSeccion(texto = "Estado de asistencia")

                FaenaActualCard(
                    nombreFaena = supervisor.faena.nombre,
                    direccion = supervisor.faena.direccion,
                    supervisor = supervisor.faena.nombreSupervisor
                )

                TarjetaPersonalEnObra(resumen = resumen)

                SeccionGuardarRegistro(
                    guardando = estado.guardando,
                    onGuardar = onGuardarRegistro
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Usuarios registrados",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )
                    TextButton(onClick = onVerTodoElPersonal) {
                        Text(text = "Ver todos", fontSize = 15.sp, color = AzulCorporativo)
                    }
                }

                estado.personalConEntrada.take(MAX_USUARIOS_EN_INICIO).forEach { trabajador ->
                    FilaTrabajador(
                        nombre = trabajador.nombre,
                        subtitulo = trabajador.cargo,
                        onClick = { onTrabajadorClick(trabajador.id) }
                    ) {
                        BadgeHora(hora = trabajador.horaEntrada.orEmpty())
                    }
                }
            }
        }
    }

    if (estado.registroGuardado) {
        AlertaLogin(
            titulo = "Registro guardado",
            mensajes = listOf("El registro de asistencia de hoy quedó guardado."),
            icono = Icons.Outlined.CheckCircle,
            colorIcono = Exito,
            fondoIcono = FondoExito,
            textoBoton = "Entendido",
            onCerrar = onCerrarAvisoGuardado
        )
    }

    estado.errorAlGuardar?.let { mensaje ->
        AlertaLogin(
            titulo = "No se pudo guardar",
            mensajes = listOf(mensaje),
            icono = Icons.Outlined.ErrorOutline,
            colorIcono = Error,
            fondoIcono = FondoError,
            textoBoton = "Entendido",
            onCerrar = onCerrarErrorAlGuardar
        )
    }
}

@Composable
private fun SeccionGuardarRegistro(
    guardando: Boolean,
    onGuardar: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "Guardar registro de hoy", fontSize = 14.sp, color = TextoSecundario)
        Button(
            onClick = onGuardar,
            enabled = !guardando,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AzulCorporativo,
                contentColor = TextoSobreAzul
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            if (guardando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = TextoSobreAzul,
                    strokeWidth = 2.dp
                )
            } else {
                Text(text = "Guardar registro", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun InicioSupervisorContentPreview() {
    SmartVoltTheme(dynamicColor = false) {
        InicioSupervisorContent(
            estado = InicioSupervisorUiState(
                cargando = false,
                supervisor = DatosMockSupervisor.supervisor,
                resumen = ResumenAsistencia(asignados = 15, presentes = 12, faltantes = 3, porRevisar = 5),
                personalConEntrada = DatosMockSupervisor.personal.filter { it.horaEntrada != null }
            ),
            onIrAAsistencia = {},
            onVerTodoElPersonal = {},
            onTrabajadorClick = {},
            onMenuClick = {},
            onEscanearQr = {},
            onGuardarRegistro = {},
            onReintentar = {},
            onCerrarAvisoGuardado = {},
            onCerrarErrorAlGuardar = {}
        )
    }
}

@Preview(showBackground = true, name = "Cargando")
@Composable
fun InicioSupervisorCargandoPreview() {
    SmartVoltTheme(dynamicColor = false) {
        InicioSupervisorContent(
            estado = InicioSupervisorUiState(cargando = true),
            onIrAAsistencia = {}, onVerTodoElPersonal = {}, onTrabajadorClick = {},
            onMenuClick = {}, onEscanearQr = {}, onGuardarRegistro = {}, onReintentar = {},
            onCerrarAvisoGuardado = {}, onCerrarErrorAlGuardar = {}
        )
    }
}