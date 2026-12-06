package com.example.smartvolt.model.repository

/**
 * Punto único para elegir la fuente de datos de las vistas del administrador.
 * Para conectar el backend: reemplazar el Mock por AdminRepositoryRemote (ver INSTRUCCIONES.md).
 * En pruebas unitarias se puede inyectar un repositorio falso en el constructor de cada ViewModel.
 */
object AdminRepositoryProvider {
    var repositorio: AdminRepository = MockAdminRepository()
}
