package com.example.smartvolt.viewmodel

import com.example.smartvolt.model.domain.FiltroNotificacion
import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import com.example.smartvolt.model.repository.supervisor.mock.MockNotificacionRepository
import com.example.smartvolt.model.repository.supervisor.mock.MockSupervisorRepository
import com.example.smartvolt.testutil.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class NotificacionesViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private fun viewModel() = NotificacionesViewModel(
        supervisorRepository = MockSupervisorRepository(),
        notificacionRepository = MockNotificacionRepository(),
        fechaHoyIso = { DatosMockSupervisor.FECHA_HOY }
    )

    @Test
    fun `carga las notificaciones y cuenta las no leidas`() = runTest {
        val vm = viewModel()

        advanceUntilIdle()

        assertEquals(5, vm.estado.value.notificaciones.size)
        assertEquals(3, vm.estado.value.sinLeer)
        assertEquals(DatosMockSupervisor.FECHA_HOY, vm.estado.value.hoyIso)
    }

    @Test
    fun `agrupa por dia con hoy primero`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        val grupos = vm.estado.value.grupos

        assertEquals(listOf("2026-12-03", "2026-12-02"), grupos.map { it.first })
        assertEquals(listOf(3, 2), grupos.map { it.second.size })
    }

    @Test
    fun `el filtro por categoria muestra solo esa categoria`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        vm.cambiarFiltro(FiltroNotificacion.INCIDENCIAS)

        assertEquals(2, vm.estado.value.grupos.sumOf { it.second.size })
    }

    @Test
    fun `marcar una como leida baja el contador`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        vm.marcarComoLeida(vm.estado.value.notificaciones.first { !it.leida })
        advanceUntilIdle()

        assertEquals(2, vm.estado.value.sinLeer)
    }

    @Test
    fun `marcar todas como leidas deja el contador en cero`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        vm.marcarTodasComoLeidas()
        advanceUntilIdle()

        assertEquals(0, vm.estado.value.sinLeer)
    }
}