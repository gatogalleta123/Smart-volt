package com.example.smartvolt.ui.components.perfil

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvolt.model.domain.Supervisor
import com.example.smartvolt.ui.components.botones.BotonContorno
import com.example.smartvolt.ui.components.comunes.CargandoIndicador
import com.example.smartvolt.ui.components.comunes.DialogoTarjeta
import com.example.smartvolt.ui.components.comunes.ErrorReintentar
import com.example.smartvolt.ui.theme.TextoPrincipal

/** Perfil del supervisor (solo lectura). Recibe datos y eventos, sin ViewModel. */
@Composable
fun PerfilSupervisorDialog(
    supervisor: Supervisor?,
    cargando: Boolean,
    error: String?,
    onReintentar: () -> Unit,
    onVolver: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    DialogoTarjeta(onCerrar = onVolver) {
        Text(
            text = "Perfil del supervisor",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextoPrincipal
        )

        when {
            cargando && supervisor == null ->
                CargandoIndicador(modifier = Modifier.fillMaxWidth().height(120.dp))

            supervisor == null ->
                ErrorReintentar(
                    mensaje = error ?: "No se pudo cargar el perfil",
                    onReintentar = onReintentar,
                    modifier = Modifier.fillMaxWidth()
                )

            else -> {
                AvatarTrabajador(tamano = 96.dp)
                Text(
                    text = supervisor.nombre,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoPrincipal
                )
                Text(text = supervisor.cargo, fontSize = 16.sp, color = TextoPrincipal)
                Column {
                    Text(text = supervisor.faena.nombre, fontSize = 16.sp, color = TextoPrincipal)
                    Text(text = supervisor.faena.direccion, fontSize = 16.sp, color = TextoPrincipal)
                }
            }
        }

        BotonContorno(
            texto = "Cerrar sesión",
            onClick = onCerrarSesion,
            modifier = Modifier.fillMaxWidth()
        )
        BotonContorno(texto = "Volver", onClick = onVolver, modifier = Modifier.fillMaxWidth())    }
}