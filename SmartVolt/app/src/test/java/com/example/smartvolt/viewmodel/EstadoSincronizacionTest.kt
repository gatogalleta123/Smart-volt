package com.example.smartvolt.viewmodel

import com.example.smartvolt.model.repository.ResultadoSincronizacion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EstadoSincronizacionTest {

    @Test
    fun `sin sesion pide iniciar sesion de nuevo`() {
        val estado = ResultadoSincronizacion(sinSesion = true).aEstado()
        assertTrue(estado.esError)
        assertTrue(estado.mensaje.contains("sesión"))
    }

    @Test
    fun `sin conexion informa que las marcas siguen guardadas`() {
        val estado = ResultadoSincronizacion(sinConexion = true).aEstado()
        assertTrue(estado.esError)
        assertTrue(estado.mensaje.contains("siguen guardadas"))
    }

    @Test
    fun `marcas rechazadas muestran el codigo http y cuantas se enviaron`() {
        val estado = ResultadoSincronizacion(enviadas = 1, rechazadas = 2, codigoHttp = 500).aEstado()
        assertTrue(estado.esError)
        assertEquals("El servidor rechazó 2 marca(s) (HTTP 500). Se enviaron 1.", estado.mensaje)
    }

    @Test
    fun `sin pendientes no es un error`() {
        val estado = ResultadoSincronizacion().aEstado()
        assertFalse(estado.esError)
        assertEquals("No hay marcas pendientes para sincronizar.", estado.mensaje)
    }

    @Test
    fun `una marca enviada usa singular`() {
        assertEquals("Se sincronizó 1 marca.", ResultadoSincronizacion(enviadas = 1).aEstado().mensaje)
    }

    @Test
    fun `varias marcas enviadas usan plural`() {
        assertEquals("Se sincronizaron 3 marcas.", ResultadoSincronizacion(enviadas = 3).aEstado().mensaje)
    }
}