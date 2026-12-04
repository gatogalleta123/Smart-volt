package com.example.smartvolt.geo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EsquemaFaenaTest {

    private val perimetro = Perimetro("Faena de prueba", -33.4489, -70.6693, 150.0)

    @Test
    fun marcaEnElCentro_quedaEnElMedio() {
        val pos = EsquemaFaena.posicionEn(perimetro.latCentro, perimetro.lonCentro, perimetro)
        assertEquals(0.5f, pos.x, 0.001f)
        assertEquals(0.5f, pos.y, 0.001f)
        assertFalse(pos.fueraDeEscala)
    }

    @Test
    fun marcaAlNorte_quedaArribaDelCentro() {
        val pos = EsquemaFaena.posicionEn(perimetro.latCentro + 0.0005, perimetro.lonCentro, perimetro)
        assertTrue(pos.y < 0.5f)
        assertEquals(0.5f, pos.x, 0.001f)
        assertFalse(pos.fueraDeEscala)
    }

    @Test
    fun marcaAlEste_quedaALaDerechaDelCentro() {
        val pos = EsquemaFaena.posicionEn(perimetro.latCentro, perimetro.lonCentro + 0.0005, perimetro)
        assertTrue(pos.x > 0.5f)
        assertEquals(0.5f, pos.y, 0.001f)
    }

    @Test
    fun marcaMuyLejana_seAcotaAlBordeYSeMarcaFueraDeEscala() {
        val pos = EsquemaFaena.posicionEn(perimetro.latCentro + 0.003, perimetro.lonCentro, perimetro)
        assertEquals(EsquemaFaena.MARGEN, pos.y, 0.0001f)
        assertTrue(pos.fueraDeEscala)
    }
}