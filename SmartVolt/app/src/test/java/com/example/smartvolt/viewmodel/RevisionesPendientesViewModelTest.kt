package com.example.smartvolt.viewmodel

import com.example.smartvolt.model.domain.FiltroIncidencia
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.model.repository.supervisor.IncidenciaRepository
import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import com.example.smartvolt.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class RevisionesPendientesViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = mockk<IncidenciaRepository>()

    @Test
    fun `carga las incidencias pendientes`() = runTest {
        coEvery { repo.obtenerPendientes() } returns DatosMockSupervisor.incidencias
        val vm = RevisionesPendientesViewModel(repo)

        advanceUntilIdle()

        assertEquals(5, vm.estado.value.incidencias.size)
        assertEquals(false, vm.estado.value.cargando)
    }

    @Test
    fun `los filtros separan validacion de ubicacion`() = runTest {
        coEvery { repo.obtenerPendientes() } returns DatosMockSupervisor.incidencias
        val vm = RevisionesPendientesViewModel(repo)
        advanceUntilIdle()

        vm.cambiarFiltro(FiltroIncidencia.VALIDACION)
        assertEquals(1, vm.estado.value.filtradas.size)

        vm.cambiarFiltro(FiltroIncidencia.UBICACION)
        assertEquals(4, vm.estado.value.filtradas.size)

        vm.cambiarFiltro(FiltroIncidencia.TODAS)
        assertEquals(5, vm.estado.value.filtradas.size)
    }

    @Test
    fun `seleccionar y cerrar el detalle actualiza la seleccion`() = runTest {
        coEvery { repo.obtenerPendientes() } returns DatosMockSupervisor.incidencias
        val vm = RevisionesPendientesViewModel(repo)
        advanceUntilIdle()
        val primera = DatosMockSupervisor.incidencias.first()

        vm.seleccionar(primera)
        assertEquals(primera, vm.estado.value.seleccionada)

        vm.cerrarDetalle()
        assertNull(vm.estado.value.seleccionada)
    }

    @Test
    fun `un error de datos queda en el estado`() = runTest {
        coEvery { repo.obtenerPendientes() } throws ErrorDeDatosException("Sin conexión")
        val vm = RevisionesPendientesViewModel(repo)

        advanceUntilIdle()

        assertEquals("Sin conexión", vm.estado.value.error)
    }
}