package com.example.smartvolt

import com.example.smartvolt.model.domain.DatosAdmin
import com.example.smartvolt.model.domain.EstadoSolicitud
import com.example.smartvolt.model.domain.FaenaAdmin
import com.example.smartvolt.model.domain.SolicitudCorreccion
import com.example.smartvolt.model.domain.TipoSolicitud
import com.example.smartvolt.model.remote.FormularioFaenaApi
import com.example.smartvolt.model.remote.LoginRequestApi
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminApiContractTest {
    private val gson = Gson()

    @Test
    fun `login request mantiene nombres del DTO Spring`() {
        val json = gson.toJson(LoginRequestApi("admin@example.com", "dummy-password"))

        assertEquals(
            """{"correo":"admin@example.com","password":"dummy-password"}""",
            json
        )
    }

    @Test
    fun `formulario de faena incluye coordenadas y radio requeridos por backend`() {
        val formulario = FormularioFaenaApi(
            nombre = "Faena de prueba",
            direccion = "Dirección ficticia",
            latCentro = -33.2011,
            lonCentro = -70.6724,
            radioMetros = 250.0,
            activa = true
        )
        val json = gson.toJson(formulario)

        listOf("nombre", "direccion", "latCentro", "lonCentro", "radioMetros", "activa")
            .forEach { campo -> assertTrue("Falta $campo en $json", json.contains("\"$campo\"")) }
    }

    @Test
    fun `DTOs administrativos del backend se deserializan con enums y coordenadas`() {
        val perfil = gson.fromJson(
            """{"idAdmin":"ADM-001","nombreCompleto":"Admin Ejemplo","cargo":"Administrador","rol":"Administrador","faenaAsignada":"Faena Los Aromos","fotoPendiente":true}""",
            DatosAdmin::class.java
        )
        val faena = gson.fromJson(
            """{"id":"F-3","nombre":"Faena Los Aromos","direccion":"Camino Los Aromos 450","latCentro":-33.2011,"lonCentro":-70.6724,"radioMetros":250.0,"supervisor":"Andrés Morales","trabajadoresAsignados":6,"activa":true}""",
            FaenaAdmin::class.java
        )
        val solicitud = gson.fromJson(
            """{"id":"SOL-2","tipo":"OLVIDO_SALIDA","estado":"PENDIENTE","trabajador":"Juan Pérez","cargo":"Operario","faena":"Faena Los Aromos","marca":null,"descripcion":"Solicitud de prueba","solicitadoPor":"Juan Pérez","motivoRechazo":null,"resolucion":null}""",
            SolicitudCorreccion::class.java
        )

        assertEquals("ADM-001", perfil.idAdmin)
        assertEquals(-33.2011, faena.latCentro!!, 0.00001)
        assertEquals(-70.6724, faena.lonCentro!!, 0.00001)
        assertEquals("SOL-2", solicitud.id)
        assertEquals(TipoSolicitud.OLVIDO_SALIDA, solicitud.tipo)
        assertEquals(EstadoSolicitud.PENDIENTE, solicitud.estado)
        assertNull(solicitud.marca)
    }
}
