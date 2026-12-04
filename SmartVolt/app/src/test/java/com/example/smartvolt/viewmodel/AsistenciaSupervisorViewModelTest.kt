package com.example.smartvolt.viewmodel

import com.example.smartvolt.model.domain.FiltroAsistencia
import com.example.smartvolt.model.domain.ResumenAsistencia
import com.example.smartvolt.model.repository.supervisor.AsistenciaSupervisorRepository
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.model.repository.supervisor.PersonalRepository
import com.example.smartvolt.model.repository.supervisor.SupervisorRepository
import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import com.example.smartvolt.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class AsistenciaSupervisorViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val supervisorRepo = mockk<SupervisorRepository>()
    private val personalRepo = mockk<PersonalRepository>()
    private val asistenciaRepo = mockk<AsistenciaSupervisorRepository>()

    private fun stubsExitosos() {
        coEvery { supervisorRepo.obtenerPerfil() } returns DatosMockSupervisor.supervisor
        coEvery { personalRepo.obtenerPersonal() } returns DatosMockSupervisor.personal
        coEvery { asistenciaRepo.obtenerResumenDelDia(any()) } returns
                ResumenAsistencia(asignados = 15, presentes = 12, faltantes = 3, porRevisar = 5)
    }

    private fun viewModel() = AsistenciaSupervisorViewModel(
        supervisorRepository = supervisorRepo,
        personalRepository = personalRepo,
        asistenciaRepository = asistenciaRepo,
        fechaHoyIso = { DatosMockSupervisor.FECHA_HOY }
    )

    @Test
    fun `carga el personal y la fecha del dia`() = runTest {
        stubsExitosos()
        val vm = viewModel()

        advanceUntilIdle()

        assertFalse(vm.estado.value.cargando)
        assertEquals(15, vm.estado.value.personal.size)
        assertEquals(DatosMockSupervisor.FECHA_HOY, vm.estado.value.fechaIso)
    }

    @Test
    fun `los filtros reparten al personal sin solaparse`() = runTest {
        stubsExitosos()
        val vm = viewModel()
        advanceUntilIdle()

        vm.cambiarFiltro(FiltroAsistencia.PENDIENTES)
        assertEquals(5, vm.estado.value.personalFiltrado.size)

        vm.cambiarFiltro(FiltroAsistencia.PRESENTES)
        assertEquals(7, vm.estado.value.personalFiltrado.size)

        vm.cambiarFiltro(FiltroAsistencia.FALTANTES)
        assertEquals(3, vm.estado.value.personalFiltrado.size)

        vm.cambiarFiltro(FiltroAsistencia.TODOS)
        assertEquals(15, vm.estado.value.personalFiltrado.size)
    }

    @Test
    fun `la busqueda ignora tildes mayusculas y espacios`() = runTest {
        stubsExitosos()
        val vm = viewModel()
        advanceUntilIdle()

        vm.cambiarBusqueda("  LÓPEZ ")

        assertEquals(listOf("Carlos López"), vm.estado.value.personalFiltrado.map { it.nombre })
    }

    @Test
    fun `filtro y busqueda se combinan`() = runTest {
        stubsExitosos()
        val vm = viewModel()
        advanceUntilIdle()

        vm.cambiarFiltro(FiltroAsistencia.FALTANTES)
        vm.cambiarBusqueda("lopez")

        assertEquals(0, vm.estado.value.personalFiltrado.size)
    }

    @Test
    fun `un error de datos queda en el estado`() = runTest {
        stubsExitosos()
        coEvery { personalRepo.obtenerPersonal() } throws ErrorDeDatosException("Sin conexión")
        val vm = viewModel()

        advanceUntilIdle()

        assertEquals("Sin conexión", vm.estado.value.error)
        assertFalse(vm.estado.value.cargando)
    }
}