package com.example.smartvolt.ui.view

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.smartvolt.model.remote.SesionAutenticada
import com.example.smartvolt.ui.theme.AzulCorporativo
import com.example.smartvolt.ui.theme.FondoPrincipal
import com.example.smartvolt.ui.theme.Superficie
import com.example.smartvolt.ui.theme.TextoPrincipal
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

@Composable
fun PantallaQrFaena(onVolver: () -> Unit) {
    val faenaId = SesionAutenticada.actual?.faenaId
    val qrBitmap = remember(faenaId) {
        faenaId?.let { generarQr("SMARTVOLT:FAENA:$it") }
    }

    Dialog(
        onDismissRequest = onVolver,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            shape = RoundedCornerShape(24.dp),
            color = Superficie
        ) {
            Column(
                modifier = Modifier
                    .background(FondoPrincipal)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Código QR de la faena",
                    color = TextoPrincipal,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "Código QR de la faena $faenaId",
                        modifier = Modifier.size(240.dp)
                    )
                    Text(
                        text = "Faena #$faenaId",
                        color = TextoPrincipal,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = "La sesión no contiene una faena asignada, por lo que no se puede generar el QR.",
                        color = TextoPrincipal,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = "Este código identifica la faena y no registra una asistencia por sí solo.",
                    color = TextoPrincipal,
                    textAlign = TextAlign.Center
                )
                Button(onClick = onVolver) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null
                    )
                    Text("Volver", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}

private fun generarQr(valor: String): Bitmap {
    val size = 512
    val matriz = QRCodeWriter().encode(valor, BarcodeFormat.QR_CODE, size, size)
    val pixels = IntArray(size * size) { index ->
        val x = index % size
        val y = index / size
        if (matriz[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
    }
    return Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).apply {
        setPixels(pixels, 0, size, 0, 0, size, size)
    }
}
