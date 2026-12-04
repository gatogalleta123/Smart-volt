package com.example.smartvolt.model.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReglasLoginTest {

    @Test
    fun `credenciales con formato correcto son validas`() {
        assertTrue(validarFormatoLogin("trabajador@smartvolt.cl", "Hola#1234").esValido)
    }

    @Test
    fun `correo sin arroba marca el correo como invalido`() {
        val r = validarFormatoLogin("trabajador.smartvolt.cl", "Hola#1234")
        assertTrue(r.correoInvalido)
        assertFalse(r.passInvalida)
    }

    @Test
    fun `dominio distinto al corporativo es rechazado`() {
        assertTrue(validarFormatoLogin("alguien@gmail.com", "Hola#1234").correoInvalido)
    }

    @Test
    fun `contrasena corta sin mayuscula ni simbolo acumula tres errores`() {
        val r = validarFormatoLogin("trabajador@smartvolt.cl", "hola1")
        assertTrue(r.passInvalida)
        assertEquals(3, r.mensajes.size)
    }
}