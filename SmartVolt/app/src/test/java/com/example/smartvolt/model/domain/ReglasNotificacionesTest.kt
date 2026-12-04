package com.example.smartvolt.model.domain

import com.example.smartvolt.ui.util.etiquetaDia
import org.junit.Assert.assertEquals
import org.junit.Test

class ReglasNotificacionesTest {

    private fun notificacion(
        id: String,
        categoria: CategoriaNotificacion,
        fechaIso: String,
        hora: String,
        leida: Boolean = false
    ) = Notificacion(
        id = id, titulo = "Título $id", descripcion = "Detalle $id",
        categoria = categoria, fechaIso = fechaIso, hora = hora, leida = leida
    )

    private val lista = listOf(
        notificacion("1", CategoriaNotificacion.ASISTENCIA, "2026-12-03", "09:00"),
        notificacion("2", CategoriaNotificacion.INCIDENCIAS, "2026-12-03", "09:15"),
        notificacion("3", CategoriaNotificacion.SISTEMA, "2026-12-02", "08:00", leida = true),
        notificacion("4", CategoriaNotificacion.INCIDENCIAS, "2026-12-02", "19:05", leida = true)
    )

    @Test
    fun filtro_todas_devuelveTodo() {
        assertEquals(4, lista.filtrarNotificaciones(FiltroNotificacion.TODAS).size)
    }

    @Test
    fun filtro_porCategoria_soloIncluyeEsaCategoria() {
        val incidencias = lista.filtrarNotificaciones(FiltroNotificacion.INCIDENCIAS)
        assertEquals(listOf("2", "4"), incidencias.map { it.id })
    }

    @Test
    fun contarSinLeer_ignoraLasLeidas() {
        assertEquals(2, lista.contarSinLeer())
    }

    @Test
    fun agruparPorFecha_ordenaDiasYHorasDeMasRecienteAMasAntigua() {
        val grupos = lista.agruparPorFecha()
        assertEquals(listOf("2026-12-03", "2026-12-02"), grupos.map { it.first })
        assertEquals(listOf("2", "1"), grupos[0].second.map { it.id })
        assertEquals(listOf("4", "3"), grupos[1].second.map { it.id })
    }

    @Test
    fun etiquetaDia_distingueHoyYAyer() {
        assertEquals("Hoy", etiquetaDia("2026-12-03", "2026-12-03"))
        assertEquals("Ayer", etiquetaDia("2026-12-02", "2026-12-03"))
    }
}