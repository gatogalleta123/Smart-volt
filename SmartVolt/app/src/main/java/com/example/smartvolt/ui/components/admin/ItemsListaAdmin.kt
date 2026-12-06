package com.example.smartvolt.ui.components.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.model.domain.FormatoAdmin
import com.example.smartvolt.model.domain.RemuneracionTrabajador
import com.example.smartvolt.model.domain.UsuarioAdmin
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.Exito
import com.example.smartvolt.ui.theme.Pendiente
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.SuperficieSecundaria
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.example.smartvolt.ui.theme.TextoSecundario

@Composable
fun ItemUsuarioAdmin(usuario: UsuarioAdmin, onEditar: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onEditar).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(SuperficieSecundaria),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = AzulCorporativo, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(usuario.nombre, fontSize = 17.sp, color = TextoPrincipal)
                Text(usuario.cargo, fontSize = 13.sp, color = TextoSecundario)
            }
            Text(
                text = if (usuario.activo) "Activo" else "Inactivo",
                fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (usuario.activo) Exito else Pendiente
            )
            Spacer(modifier = Modifier.width(12.dp))
            Icon(Icons.Outlined.Edit, contentDescription = "Editar ${usuario.nombre}", tint = AzulCorporativo)
        }
    }
}

@Composable
fun ItemRemuneracionAdmin(r: RemuneracionTrabajador, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(r.nombre, fontSize = 17.sp, color = TextoPrincipal)
                Text(r.cargo, fontSize = 13.sp, color = TextoSecundario)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${FormatoAdmin.pesos(r.bruto)} bruto", fontSize = 13.sp, color = TextoSecundario)
                Text("${FormatoAdmin.pesos(r.liquido)} líquido", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
            }
        }
    }
}

/** Botón pequeño de acción secundaria (Calendario / Mes / Horas extra). */
@Composable
fun PildoraAccionAdmin(texto: String, icono: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Superficie)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, contentDescription = null, tint = AzulCorporativo, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(texto, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AzulCorporativo)
    }
}
