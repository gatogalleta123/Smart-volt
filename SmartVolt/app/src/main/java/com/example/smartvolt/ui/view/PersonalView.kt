package com.example.smartvolt.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvolt.geo.Perimetro
import com.example.smartvolt.model.domain.PuntoMapa
import com.example.smartvolt.model.domain.ResumenAsistencia
import com.example.smartvolt.model.domain.TrabajadorFaena
import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import com.example.smartvolt.ui.components.asistencia.BadgeEstado
import com.example.smartvolt.ui.components.comunes.CargandoIndicador
import com.example.smartvolt.ui.components.comunes.ErrorReintentar
import com.example.smartvolt.ui.components.contadores.FilaContadores
import com.example.smartvolt.ui.components.contadores.TarjetaContador
import com.example.smartvolt.ui.components.encabezados.HeaderSupervisor
import com.example.smartvolt.ui.components.filtros.FiltroChips
import com.example.smartvolt.ui.components.personal.AccionesEstadoTrabajador
import com.example.smartvolt.ui.components.personal.FilaTrabajador
import com.example.smartvolt.ui.components.personal.TarjetaFaena
import com.example.smartvolt.ui.components.personal.estadoEnPersonal
import com.example.smartvolt.ui.components.personal.subtituloPersonal
import com.example.smartvolt.ui.components.ubicacion.MapaFaenaCard
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.AzulRey
import com.example.smartvolt.ui.theme.Error
import com.example.smartvolt.ui.theme.Exito
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.SmartVoltTheme
import com.example.smartvolt.ui.theme.SuperficieSecundaria
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.ui.util.fechaCorta
import com.example.smartvolt.viewmodel.PersonalUiState
import com.example.smartvolt.viewmodel.PersonalViewModel
import com.example.smartvolt.viewmodel.VistaPersonal
import com.example.smartvolt.viewmodel.fabricaViewModel

/** Versión con estado: obtiene los datos del ViewModel. */
@Composable
fun PersonalView(
    onTrabajadorClick: (String) -> Unit = {},
    onMenuClick: () -> Unit = {},
    onEscanearQr: () -> Unit = {},
    viewModel: PersonalViewModel = viewModel(factory = fabricaViewModel { PersonalViewModel() })
) {
    val estado by viewModel.estado.collectAsState()

    PersonalContent(
        estado = estado,
        onCambiarVista = viewModel::cambiarVista,
        onTrabajadorClick = onTrabajadorClick,
        onMenuClick = onMenuClick,
        onEscanearQr = onEscanearQr,
        onReintentar = viewModel::cargar
    )
}

/** Versión sin ViewModel: solo estado y eventos. Es la que se previsualiza. */
@Composable
fun PersonalContent(
    estado: PersonalUiState,
    onCambiarVista: (VistaPersonal) -> Unit,
    onTrabajadorClick: (String) -> Unit,
    onMenuClick: () -> Unit,
    onEscanearQr: () -> Unit,
    onReintentar: () -> Unit
) {
    val supervisor = estado.supervisor
    val resumen = estado.resumen

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPrincipal)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AzulRey)
                .statusBarsPadding()
        ) {
            HeaderSupervisor(
                nombre = supervisor?.nombre?.substringBefore(" ") ?: "Supervisor",
                onMenuClick = onMenuClick,
                onQrClick = onEscanearQr
            )
        }

        when {
            estado.cargando && resumen == null ->
                CargandoIndicador(modifier = Modifier.fillMaxSize())

            supervisor == null || resumen == null ->
                ErrorReintentar(
                    mensaje = estado.error ?: "No se pudo cargar el personal",
                    onReintentar = onReintentar,
                    modifier = Modifier.fillMaxSize()
                )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Personal de la obra",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    TarjetaFaena(
                        faena = supervisor.faena,
                        momento = "Hoy · ${fechaCorta(estado.fechaIso)} · ${estado.horaConsulta}"
                    )
                }
                item {
                    FilaContadores {
                        TarjetaContador(resumen.asignados, "Asignados", AzulCorporativo, Modifier.weight(1f))
                        TarjetaContador(resumen.presentes, "Presentes", Exito, Modifier.weight(1f))
                        TarjetaContador(resumen.faltantes, "Faltantes", Error, Modifier.weight(1f))
                    }
                }
                item {
                    FiltroChips(
                        opciones = VistaPersonal.entries,
                        seleccionada = estado.vista,
                        etiqueta = { it.etiqueta },
                        onSeleccionar = onCambiarVista
                    )
                }

                when (estado.vista) {
                    VistaPersonal.LISTA -> seccionLista(estado.personal, onTrabajadorClick)
                    VistaPersonal.MAPA -> seccionMapa(
                        perimetro = supervisor.faena.perimetro,
                        puntos = estado.puntosMapa,
                        sinUbicacion = estado.sinUbicacion,
                        onTrabajadorClick = onTrabajadorClick
                    )
                }
            }
        }
    }
}

private fun LazyListScope.seccionLista(
    personal: List<TrabajadorFaena>,
    onTrabajadorClick: (String) -> Unit
) {
    item(key = "titulo_lista") { TituloLista("Trabajadores asignados · ${personal.size}") }
    items(personal, key = { "lista_${it.id}" }) { trabajador ->
        FilaTrabajador(
            nombre = trabajador.nombre,
            subtitulo = trabajador.subtituloPersonal(),
            onClick = { onTrabajadorClick(trabajador.id) },
            modifier = Modifier.animateItem()
        ) {
            AccionesEstadoTrabajador(trabajador.estadoEnPersonal())
        }
    }
}

private fun LazyListScope.seccionMapa(
    perimetro: Perimetro,
    puntos: List<PuntoMapa>,
    sinUbicacion: Int,
    onTrabajadorClick: (String) -> Unit
) {
    item(key = "mapa") { MapaFaenaCard(perimetro = perimetro, puntos = puntos) }
    item(key = "titulo_mapa") { TituloLista("Marcas con ubicación · ${puntos.size}") }
    items(puntos, key = { "mapa_${it.trabajadorId}" }) { punto ->
        FilaTrabajador(
            nombre = punto.nombre,
            subtitulo = punto.descripcionUbicacion(),
            onClick = { onTrabajadorClick(punto.trabajadorId) },
            modifier = Modifier.animateItem()
        ) {
            BadgeEstado(
                texto = if (punto.dentroDelPerimetro) "Dentro" else "Fuera",
                fondo = SuperficieSecundaria,
                colorTexto = if (punto.dentroDelPerimetro) Exito else Error,
                tamanoTexto = 13.sp
            )
        }
    }
    if (sinUbicacion > 0) {
        item(key = "nota_sin_ubicacion") {
            Text(
                text = "$sinUbicacion trabajadores sin entrada no aparecen en el mapa.",
                fontSize = 13.sp,
                color = TextoSecundario
            )
        }
    }
}

private fun PuntoMapa.descripcionUbicacion(): String =
    if (dentroDelPerimetro) "Entrada $hora · Dentro del perímetro"
    else "Entrada $hora · $metrosFueraDelLimite m fuera del límite"

@Composable
private fun TituloLista(texto: String) {
    Text(
        text = texto,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextoPrincipal,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PersonalContentPreview() {
    SmartVoltTheme(dynamicColor = false) {
        PersonalContent(
            estado = PersonalUiState(
                cargando = false,
                supervisor = DatosMockSupervisor.supervisor,
                resumen = ResumenAsistencia(asignados = 15, presentes = 12, faltantes = 3, porRevisar = 5),
                personal = DatosMockSupervisor.personal,
                fechaIso = DatosMockSupervisor.FECHA_HOY,
                horaConsulta = "09:30"
            ),
            onCambiarVista = {},
            onTrabajadorClick = {},
            onMenuClick = {},
            onEscanearQr = {},
            onReintentar = {}
        )
    }
}