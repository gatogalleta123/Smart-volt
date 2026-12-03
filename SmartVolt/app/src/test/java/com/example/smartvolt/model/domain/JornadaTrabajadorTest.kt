package com.example.smartvolt.model.domain

import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JornadaTrabajadorTest {

    private val perimetro = DatosMockSupervisor.faena.perimetro
    private val marcasJuan = DatosMockSupervisor.marcasHistoricas.filter { it.trabajadorId == "SV-001" }

    @Test
    fun `resumen de hoy toma la entrada y deja la salida vacia`() {
        val resumen = ResumenJornada.de(marcasJuan, DatosMockSupervisor.FECHA_HOY)
        assertEquals("09:00", resumen.entrada?.marca?.hora)
        assertNull(resumen.salida)
    }

    @Test
    fun `resumen de ayer ignora colaciones y toma entrada y salida`() {
        val resumen = ResumenJornada.de(marcasJuan, DatosMockSupervisor.FECHA_AYER)
        assertEquals("08:55", resumen.entrada?.marca?.hora)
        assertEquals("17:30", resumen.salida?.marca?.hora)
    }

    @Test
    fun `resumen de un dia sin marcas queda vacio`() {
        val resumen = ResumenJornada.de(marcasJuan, "2026-11-30")
        assertFalse(resumen.tieneEntrada)
        assertNull(resumen.salida)
    }

    @Test
    fun `puntos del dia incluye solo a quienes marcaron y pone primero a los de fuera`() {
        val puntos = puntosDelDia(DatosMockSupervisor.marcasDeHoy, perimetro)
        assertEquals(12, puntos.size)
        assertEquals("SV-003", puntos.first().trabajadorId)
        assertFalse(puntos.first().dentroDelPerimetro)
        assertTrue(puntos.drop(1).all { it.dentroDelPerimetro })
    }

    @Test
    fun `carlos lopez queda cerca de 180 m fuera del limite`() {
        val carlos = puntosDelDia(DatosMockSupervisor.marcasDeHoy, perimetro)
            .first { it.trabajadorId == "SV-003" }
        assertTrue(carlos.metrosFueraDelLimite in 170..200)
    }

    @Test
    fun `una marca sin coordenadas no genera punto`() {
        val sinCoordenadas = DatosMockSupervisor.marcasDeHoy.first().copy(latitud = null)
        assertNull(sinCoordenadas.aPuntoMapa(perimetro))
    }

    @Test
    fun `puntos del dia deja una sola marca por trabajador`() {
        val duplicadas = DatosMockSupervisor.marcasDeHoy + DatosMockSupervisor.marcasDeHoy
        assertEquals(12, puntosDelDia(duplicadas, perimetro).size)
    }
}