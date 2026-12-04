package com.example.smartvolt.model.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarioMesTest {

    private fun marca(id: String, trabajadorId: String, estado: EstadoMarca) = MarcaPersonal(
        trabajadorId = trabajadorId,
        trabajadorNombre = "Trabajador $trabajadorId",
        fechaIso = "2026-12-03",
        marca = RegistroMarca(id = id, tipo = TipoMarca.ENTRADA, hora = "09:00", estado = estado)
    )

    @Test
    fun diciembre2026_empiezaEnMartes_yCompletaSemanas() {
        val celdas = celdasDelMes(2026, 11)
        assertEquals(0, celdas[0])   // lunes vacío
        assertEquals(1, celdas[1])   // 1 dic 2026 es martes
        assertEquals(0, celdas.size % 7)
        assertEquals(31, celdas.max())
    }

    @Test
    fun febrero2026_empiezaEnDomingo() {
        val celdas = celdasDelMes(2026, 1)
        assertEquals(List(6) { 0 }, celdas.take(6))
        assertEquals(1, celdas[6])
        assertEquals(28, diasEnMes(2026, 1))
    }

    @Test
    fun isoDe_formateaConMesBaseCero() {
        assertEquals("2026-12-03", isoDe(2026, 11, 3))
        assertEquals("2026-01-09", isoDe(2026, 0, 9))
    }

    @Test
    fun partesDeIso_leeFechasValidasEInvalidas() {
        assertEquals(Triple(2026, 11, 3), partesDeIso("2026-12-03"))
        assertNull(partesDeIso("fecha-mala"))
        assertNull(partesDeIso("2026-13-01"))
    }

    @Test
    fun filtrarMarcas_combinaTrabajadorYEstado() {
        val marcas = listOf(
            marca("1", "SV-001", EstadoMarca.VALIDADA),
            marca("2", "SV-002", EstadoMarca.PENDIENTE),
            marca("3", "SV-003", EstadoMarca.PENDIENTE)
        )
        assertEquals(3, marcas.filtrarMarcas(null, FiltroEstadoMarca.TODOS).size)
        assertEquals(2, marcas.filtrarMarcas(null, FiltroEstadoMarca.POR_REVISAR).size)
        assertEquals(1, marcas.filtrarMarcas("SV-001", FiltroEstadoMarca.VALIDADAS).size)
        assertTrue(marcas.filtrarMarcas("SV-001", FiltroEstadoMarca.POR_REVISAR).isEmpty())
    }
}