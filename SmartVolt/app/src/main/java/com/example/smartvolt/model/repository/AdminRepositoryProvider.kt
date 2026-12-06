package com.example.smartvolt.model.repository

/**
 * Punto único de creación del repositorio de administrador.
 * En pruebas unitarias se puede inyectar un repositorio falso en el constructor de cada ViewModel.
 */
object AdminRepositoryProvider {
    var repositorio: AdminRepository = AdminRepositoryRemote()
}
