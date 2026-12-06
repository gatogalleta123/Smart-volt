package com.example.smartvolt.model.remote

import com.example.smartvolt.model.domain.SesionUsuario

/** Snapshot en memoria de la sesión para adjuntar JWT y contexto a las peticiones Retrofit. */
object SesionAutenticada {
    @Volatile
    var actual: SesionUsuario? = null
}
