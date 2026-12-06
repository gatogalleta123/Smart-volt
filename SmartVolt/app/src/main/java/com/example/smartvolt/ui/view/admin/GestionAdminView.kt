package com.example.smartvolt.ui.view.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.MonetizationOn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartvolt.ui.components.admin.EncabezadoPantallaAdmin
import com.example.smartvolt.ui.components.admin.LineaAuditoriaAdmin
import com.example.smartvolt.ui.components.admin.TarjetaNavegacionAdmin
import com.example.smartvolt.ui.theme.FondoPrincipal

@Composable
fun GestionAdminView(
    idAdmin: String,
    onUsuarios: () -> Unit,
    onFaenas: () -> Unit,
    onRemuneraciones: () -> Unit,
    onAvisos: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(FondoPrincipal)) {
        EncabezadoPantallaAdmin(
            titulo = "Gestión",
            icono = Icons.Filled.Business,
            subtitulo = "Administra los recursos de tu obra."
        )
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TarjetaNavegacionAdmin(Icons.Outlined.Group, "Usuarios", "Roles y asignaciones", onUsuarios)
            TarjetaNavegacionAdmin(Icons.Outlined.Business, "Faenas", "Perímetro y supervisor", onFaenas)
            // Ícono de moneda en Remuneraciones
            TarjetaNavegacionAdmin(
                Icons.Outlined.MonetizationOn, "Remuneraciones", "Sueldos brutos y líquidos · Solo lectura", onRemuneraciones
            )
            TarjetaNavegacionAdmin(Icons.Outlined.Campaign, "Avisos enviados", "Comunicaciones para tu equipo", onAvisos)
            if (idAdmin.isNotEmpty()) LineaAuditoriaAdmin("Acceso de administrador · $idAdmin")
        }
    }
}
