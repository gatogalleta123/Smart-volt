package com.example.smartvolt.model.domain

import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReglasSupervisorTest {

    private val personal = DatosMockSupervisor.personal
    private val incidencias = DatosMockSupervisor.incidencias

    @Test
    fun `cada filtro de asistencia entrega la cantidad esperada`() {
        assertEquals(15, personal.filtrarAsistencia(FiltroAsistencia.TODOS, "").size)
        assertEquals(7, personal.filtrarAsistencia(FiltroAsistencia.PRESENTES, "").size)
        assertEquals(3, personal.filtrarAsistencia(FiltroAsistencia.FALTANTES, "").size)
        assertEquals(5, personal.filtrarAsistencia(FiltroAsistencia.PENDIENTES, "").size)
    }

    @Test
    fun `los filtros no se solapan y cubren a todo el personal`() {
        val suma = listOf(FiltroAsistencia.PRESENTES, FiltroAsistencia.FALTANTES, FiltroAsistencia.PENDIENTES)
            .sumOf { personal.filtrarAsistencia(it, "").size }
        assertEquals(personal.size, suma)
    }

    @Test
    fun `la busqueda ignora tildes mayusculas y espacios`() {
        val resultado = personal.filtrarAsistencia(FiltroAsistencia.TODOS, "  LOPEZ ")
        assertEquals(listOf("Carlos López"), resultado.map { it.nombre })
    }

    @Test
    fun `la busqueda se combina con el filtro`() {
        assertEquals(1, personal.filtrarAsistencia(FiltroAsistencia.FALTANTES, "torres").size)
        assertTrue(personal.filtrarAsistencia(FiltroAsistencia.PRESENTES, "torres").isEmpty())
    }

    @Test
    fun `normalizar texto quita tildes`() {
        assertEquals("hector", normalizarTexto("Héctor"))
        assertEquals("munoz", normalizarTexto("Muñoz"))
    }

    @Test
    fun `filtros de incidencias separan validacion y ubicacion`() {
        assertEquals(5, incidencias.filtrarIncidencias(FiltroIncidencia.TODAS).size)
        assertEquals(1, incidencias.filtrarIncidencias(FiltroIncidencia.VALIDACION).size)
        assertEquals(4, incidencias.filtrarIncidencias(FiltroIncidencia.UBICACION).size)
    }

    @Test
    fun `etiqueta corta del tipo de marca`() {
        assertEquals("Entrada", TipoMarca.ENTRADA.etiquetaCorta())
        assertEquals("Salida", TipoMarca.SALIDA.etiquetaCorta())
    }
}