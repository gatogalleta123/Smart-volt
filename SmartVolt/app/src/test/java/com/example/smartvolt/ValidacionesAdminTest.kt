package com.example.smartvolt

import com.example.smartvolt.model.domain.FormularioAviso
import com.example.smartvolt.model.domain.FormularioFaena
import com.example.smartvolt.model.domain.FormularioUsuario
import com.example.smartvolt.model.domain.RolUsuario
import com.example.smartvolt.model.domain.ValidacionesAdmin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas unitarias de la lógica de validación (sin Android ni mocks: lógica pura). */
class ValidacionesAdminTest {

    @Test fun rut_valido_con_y_sin_formato() {
        assertTrue(ValidacionesAdmin.rutEsValido("11.111.111-1"))
        assertTrue(ValidacionesAdmin.rutEsValido("12345678-5"))
    }

    @Test fun rut_con_digito_verificador_incorrecto_es_invalido() {
        assertFalse(ValidacionesAdmin.rutEsValido("11.111.111-2"))
        assertNotNull(ValidacionesAdmin.validarRut("11.111.111-2"))
    }

    @Test fun nombre_requiere_nombre_y_apellido() {
        assertNotNull(ValidacionesAdmin.validarNombre("Juan"))
        assertNull(ValidacionesAdmin.validarNombre("Juan Pérez"))
    }

    @Test fun correo_invalido_devuelve_error() {
        assertNotNull(ValidacionesAdmin.validarCorreo("sin-arroba"))
        assertNull(ValidacionesAdmin.validarCorreo("nombre@example.com"))
    }

    @Test fun edicion_de_usuario_no_revalida_rut_ni_correo() {
        val form = FormularioUsuario("Juan Pérez", "", "", "Operario", "Faena Los Aromos", RolUsuario.TRABAJADOR)
        assertTrue(ValidacionesAdmin.validarUsuario(form, edicion = true).esValido)
        assertFalse(ValidacionesAdmin.validarUsuario(form, edicion = false).esValido)
    }

    @Test fun radio_de_faena_debe_estar_en_rango() {
        val base = FormularioFaena(
            "Faena Norte", "Av. Central 1200", "Andrés Morales", "150",
            latitud = "-33.4489", longitud = "-70.6693"
        )
        assertTrue(ValidacionesAdmin.validarFaena(base).esValido)
        assertNotNull(ValidacionesAdmin.validarFaena(base.copy(radio = "5")).radio)
        assertNotNull(ValidacionesAdmin.validarFaena(base.copy(radio = "abc")).radio)
        assertNotNull(ValidacionesAdmin.validarFaena(base.copy(latitud = "91")).latitud)
        assertNotNull(ValidacionesAdmin.validarFaena(base.copy(longitud = "")).longitud)
    }

    @Test fun motivo_de_rechazo_exige_minimo_10_caracteres() {
        assertEquals("El motivo es obligatorio.", ValidacionesAdmin.validarMotivoRechazo("   "))
        assertNotNull(ValidacionesAdmin.validarMotivoRechazo("corto"))
        assertNull(ValidacionesAdmin.validarMotivoRechazo("No hay antecedentes suficientes"))
    }

    @Test fun aviso_valida_titulo_y_mensaje() {
        val ok = FormularioAviso("Faena Los Aromos", "Colación", "Recuerda registrar el inicio y término.")
        assertTrue(ValidacionesAdmin.validarAviso(ok).esValido)
        assertNotNull(ValidacionesAdmin.validarAviso(ok.copy(titulo = "")).titulo)
        assertNotNull(ValidacionesAdmin.validarAviso(ok.copy(mensaje = "corto")).mensaje)
    }
}
