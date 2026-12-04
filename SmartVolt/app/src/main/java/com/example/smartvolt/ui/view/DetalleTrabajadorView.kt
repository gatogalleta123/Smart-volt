package com.example.smartvolt.ui.view

import com.example.smartvolt.ui.components.botones.BotonContorno
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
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
import com.example.smartvolt.model.domain.EstadoMarca
import com.example.smartvolt.model.domain.MarcaPersonal
import com.example.smartvolt.model.domain.ResumenJornada
import com.example.smartvolt.model.domain.TrabajadorFaena
import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import com.example.smartvolt.ui.components.asistencia.BadgeEstado
import com.example.smartvolt.ui.components.asistencia.FilaMarcaRegistro
import com.example.smartvolt.ui.components.comunes.CargandoIndicador
import com.example.smartvolt.ui.components.comunes.ErrorReintentar
import com.example.smartvolt.ui.components.encabezados.EncabezadoConVolver
import com.example.smartvolt.ui.components.perfil.AvatarTrabajador
import com.example.smartvolt.ui.components.personal.estadoEnPersonal
import com.example.smartvolt.ui.theme.Advertencia
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Borde
import com.example.smartvolt.ui.theme.Exito
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.SuperficieSecundaria
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.ui.util.fechaCorta
import com.example.smartvolt.ui.util.fechaRelativa
import com.example.smartvolt.viewmodel.DetalleTrabajadorUiState
import com.example.smartvolt.viewmodel.DetalleTrabajadorViewModel
import com.example.smartvolt.viewmodel.fabricaViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.smartvolt.ui.components.ubicacion.UbicacionMarcaDialog

/** Versión con estado. [onVerUbicacion] se conecta al diálogo de ubicación en el commit 9. */
@Composable
fun DetalleTrabajadorView(
    trabajadorId: String,
    onVolver: () -> Unit,
    viewModel: DetalleTrabajadorViewModel = viewModel(
        factory = fabricaViewModel { DetalleTrabajadorViewModel(trabajadorId) }
    )
) {
    val estado by viewModel.estado.collectAsState()
    var marcaUbicacion by remember { mutableStateOf<MarcaPersonal?>(null) }

    DetalleTrabajadorContent(
        estado = estado,
        onVolver = onVolver,
        onVerUbicacion = { marcaUbicacion = it },
        onReintentar = viewModel::cargar
    )

    val faena = estado.faena
    val marca = marcaUbicacion
    if (marca != null && faena != null) {
        UbicacionMarcaDialog(
            marca = marca,
            nombreFaena = faena.nombre,
            perimetro = faena.perimetro,
            onVolver = { marcaUbicacion = null }
        )
    }
}

@Composable
fun DetalleTrabajadorContent(
    estado: DetalleTrabajadorUiState,
    onVolver: () -> Unit,
    onVerUbicacion: (MarcaPersonal) -> Unit,
    onReintentar: () -> Unit
) {
    val trabajador = estado.trabajador

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPrincipal)
    ) {
        EncabezadoConVolver(titulo = "Detalle del trabajador", onVolver = onVolver)

        when {
            estado.cargando && trabajador == null ->
                CargandoIndicador(modifier = Modifier.fillMaxSize())

            trabajador == null ->
                ErrorReintentar(
                    mensaje = estado.error ?: "No se pudo cargar el trabajador",
                    onReintentar = onReintentar,
                    modifier = Modifier.fillMaxSize()
                )

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { TarjetaPerfilTrabajador(trabajador, estado.faena?.nombre) }
                item { TarjetaResumenJornada(estado.jornada, estado.fechaIso, onVerUbicacion) }
                item {
                    Column(modifier = Modifier.padding(top = 4.dp)) {
                        Text(
                            text = "Historial de marcas",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextoPrincipal
                        )
                        Text(
                            text = "${estado.marcas.size} marcas · de la más reciente a la más antigua",
                            fontSize = 13.sp,
                            color = TextoSecundario
                        )
                    }
                }
                if (estado.marcas.isEmpty()) {
                    item {
                        Text(
                            text = "Este trabajador aún no registra marcas.",
                            fontSize = 14.sp,
                            color = TextoSecundario
                        )
                    }
                }
                items(estado.marcas, key = { it.marca.id }) { marcaPersonal ->
                    FilaMarcaRegistro(
                        titulo = marcaPersonal.marca.tipo.tituloDisplay,
                        detalle = "${fechaRelativa(marcaPersonal.fechaIso, estado.fechaIso)} · " +
                                marcaPersonal.marca.hora,
                        estado = marcaPersonal.marca.estado,
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaConBorde(contenido: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Borde, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) { contenido() }
}

@Composable
private fun TarjetaPerfilTrabajador(trabajador: TrabajadorFaena, nombreFaena: String?) {
    val estadoVisible = trabajador.estadoEnPersonal()
    TarjetaConBorde {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AvatarTrabajador(tamano = 96.dp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = trabajador.nombre,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextoPrincipal
            )
            Text(
                text = "${trabajador.cargo} · ID ${trabajador.id}",
                fontSize = 15.sp,
                color = TextoSecundario
            )
            nombreFaena?.let { Text(text = it, fontSize = 14.sp, color = TextoSecundario) }
            BadgeEstado(
                texto = estadoVisible.etiqueta,
                fondo = SuperficieSecundaria,
                colorTexto = estadoVisible.color,
                tamanoTexto = 13.sp
            )
        }
    }
}

@Composable
private fun TarjetaResumenJornada(
    jornada: ResumenJornada,
    fechaIso: String,
    onVerUbicacion: (MarcaPersonal) -> Unit
) {
    val entrada = jornada.entrada
    TarjetaConBorde {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = "Resumen de jornada",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoPrincipal
                )
                Text(text = "Hoy · ${fechaCorta(fechaIso)}", fontSize = 14.sp, color = TextoSecundario)
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                DatoJornada("Entrada", entrada?.marca?.hora ?: "Sin registrar", Modifier.weight(1f))
                DatoJornada("Salida", jornada.salida?.marca?.hora ?: "Sin registrar", Modifier.weight(1f))
            }
            if (entrada != null) {
                val validada = entrada.marca.estado == EstadoMarca.VALIDADA
                BadgeEstado(
                    texto = if (validada) "Entrada validada" else "Entrada por revisar",
                    fondo = SuperficieSecundaria,
                    colorTexto = if (validada) Exito else Advertencia,
                    tamanoTexto = 13.sp
                )
            }
            BotonContorno(
                texto = "Ver ubicación",
                onClick = { entrada?.let(onVerUbicacion) },
                enabled = entrada?.latitud != null,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DatoJornada(etiqueta: String, valor: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = etiqueta, fontSize = 14.sp, color = TextoSecundario)
        Text(
            text = valor,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextoPrincipal
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DetalleTrabajadorContentPreview() {
    val marcas = DatosMockSupervisor.marcasHistoricas.filter { it.trabajadorId == "SV-001" }
    SmartVoltTheme(dynamicColor = false) {
        DetalleTrabajadorContent(
            estado = DetalleTrabajadorUiState(
                cargando = false,
                trabajador = DatosMockSupervisor.personal.first(),
                faena = DatosMockSupervisor.faena,
                marcas = marcas,
                jornada = ResumenJornada.de(marcas, DatosMockSupervisor.FECHA_HOY),
                fechaIso = DatosMockSupervisor.FECHA_HOY
            ),
            onVolver = {},
            onVerUbicacion = {},
            onReintentar = {}
        )
    }
}