package com.example.smartvolt.ui.view.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvolt.model.domain.DatosAdmin
import com.example.smartvolt.ui.components.admin.BotonAdmin
import com.example.smartvolt.ui.components.admin.ContenidoConEstado
import com.example.smartvolt.ui.components.admin.DialogoAdmin
import com.example.smartvolt.ui.components.admin.EncabezadoPantallaAdmin
import com.example.smartvolt.ui.components.admin.EstiloBotonAdmin
import com.example.smartvolt.ui.components.perfil.AvatarPerfil
import com.example.smartvolt.ui.components.perfil.BadgeAvisoFoto
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario
import com.example.smartvolt.ui.theme.Borde
import com.example.smartvolt.viewmodel.AdminPerfilViewModel

/**
 * Perfil del administrador: misma estructura que PerfilTrabajadorView (avatar, aviso de foto,
 * TarjetaSeccion + FilaDato) pero solo con Nombre, ID, Rol y Faena.
 */
@Composable
fun PerfilAdminView(
    onCerrarSesion: () -> Unit,
    viewModel: AdminPerfilViewModel = viewModel()
) {
    val estado by viewModel.perfil.collectAsState()
    var confirmarCierre by remember { mutableStateOf(false) }

    if (confirmarCierre) {
        DialogoAdmin(
            icono = Icons.AutoMirrored.Outlined.Logout,
            titulo = "¿Cerrar sesión?",
            mensaje = "Tendrás que volver a ingresar tus credenciales para acceder a SmartVolt.",
            textoPrimario = "Cerrar sesión",
            onPrimario = { confirmarCierre = false; onCerrarSesion() },
            onCerrar = { confirmarCierre = false },
            textoSecundario = "Cancelar"
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(FondoPrincipal)) {
        EncabezadoPantallaAdmin("Mi perfil", icono = Icons.Filled.Person)
        ContenidoConEstado(
            estado = estado,
            recurso = "mi perfil",
            vacioTitulo = "No se encontró el perfil",
            vacioMensaje = "Contacta al sistema para revisar tu acceso.",
            onReintentar = viewModel::cargar,
            modifier = Modifier.weight(1f)
        ) { datos ->
            PerfilContenido(datos, onCerrarSesion = { confirmarCierre = true })
        }
    }
}

@Composable
private fun PerfilContenido(datos: DatosAdmin, onCerrarSesion: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Superficie),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AvatarPerfil()
                if (datos.fotoPendiente) BadgeAvisoFoto(texto = "Tu foto de perfil está pendiente")
                Text(datos.nombreCompleto, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal, textAlign = TextAlign.Center)
                Text("${datos.cargo} · ${datos.idAdmin}", fontSize = 14.sp, color = TextoSecundario)
            }
        }

        TarjetaDatosAdmin(titulo = "Tus datos") {
            FilaDatoAdmin(etiqueta = "Nombre", valor = datos.nombreCompleto)
            FilaDatoAdmin(etiqueta = "ID", valor = datos.idAdmin)
            FilaDatoAdmin(etiqueta = "Rol", valor = datos.rol)
            FilaDatoAdmin(etiqueta = "Faena", valor = datos.faenaAsignada)
        }

        Text(
            text = buildAnnotatedString {
                append("Para cambiar tus datos personales,\n")
                withStyle(SpanStyle(color = AzulCorporativo)) { append("contacta al sistema") }
            },
            fontSize = 13.sp, lineHeight = 18.sp, textAlign = TextAlign.Center, color = TextoPrincipal,
            modifier = Modifier.fillMaxWidth()
        )

        BotonAdmin("Cerrar sesión", onCerrarSesion, estilo = EstiloBotonAdmin.CONTORNO_ROJO)
    }
}

@Composable
private fun TarjetaDatosAdmin(titulo: String, contenido: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(titulo, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AzulCorporativo)
            HorizontalDivider(color = Borde.copy(alpha = 0.5f), thickness = 1.dp)
            contenido()
        }
    }
}

@Composable
private fun FilaDatoAdmin(etiqueta: String, valor: String) {
    Column {
        Text(etiqueta, fontSize = 12.sp, color = TextoSecundario)
        Text(valor, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
    }
}
