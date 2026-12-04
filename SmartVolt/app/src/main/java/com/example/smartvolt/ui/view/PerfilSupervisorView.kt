package com.example.smartvolt.ui.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvolt.ui.components.perfil.PerfilSupervisorDialog
import com.example.smartvolt.viewmodel.PerfilSupervisorViewModel
import com.example.smartvolt.viewmodel.fabricaViewModel

/** Versión con estado del diálogo de perfil del supervisor. */
@Composable
fun PerfilSupervisorView(
    onVolver: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: PerfilSupervisorViewModel = viewModel(
        factory = fabricaViewModel { PerfilSupervisorViewModel() }
    )
) {
    val estado by viewModel.estado.collectAsState()

    PerfilSupervisorDialog(
        supervisor = estado.supervisor,
        cargando = estado.cargando,
        error = estado.error,
        onReintentar = viewModel::cargar,
        onVolver = onVolver,
        onCerrarSesion = onCerrarSesion
    )
}