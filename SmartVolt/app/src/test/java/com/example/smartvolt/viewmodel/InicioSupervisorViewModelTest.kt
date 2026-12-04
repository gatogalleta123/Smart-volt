package com.example.smartvolt.viewmodel

import com.example.smartvolt.model.domain.ResumenAsistencia
import com.example.smartvolt.model.repository.supervisor.AsistenciaSupervisorRepository
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.model.repository.supervisor.PersonalRepository
import com.example.smartvolt.model.repository.supervisor.SupervisorRepository
import com.example.smartvolt.model.repository.supervisor.mock.DatosMockSupervisor
import com.example.smartvolt.testutil.MainDispatcherRule
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class InicioSupervisorViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val supervisorRepo = mockk<SupervisorRepository>()
    private val personalRepo = mockk<PersonalRepository>()
    private val asistenciaRepo = mockk<AsistenciaSupervisorRepository>()
    private val resumen = ResumenAsistencia(asignados = 15, presentes = 12, faltantes = 3, porRevisar = 5)

    private fun stubsExitosos() {
        coEvery { supervisorRepo.obtenerPerfil() } returns DatosMockSupervisor.supervisor
        coEvery { personalRepo.obtenerPersonal() } returns DatosMockSupervisor.personal
        coEvery { asistenciaRepo.obtenerResumenDelDia(any()) } returns resumen
    }

    private fun viewModel() = InicioSupervisorViewModel(
        supervisorRepository = supervisorRepo,
        personalRepository = personalRepo,
        asistenciaRepository = asistenciaRepo,
        fechaHoyIso = { DatosMockSupervisor.FECHA_HOY }
    )

    @Test
    fun `carga perfil resumen y solo el personal con entrada`() = runTest {
        stubsExitosos()
        val vm = viewModel()

        advanceUntilIdle()

        val estado = vm.estado.value
        assertFalse(estado.cargando)
        assertEquals(DatosMockSupervisor.supervisor, estado.supervisor)
        assertEquals(resumen, estado.resumen)
        assertEquals(12, estado.personalConEntrada.size)
        assertTrue(estado.personalConEntrada.all { it.horaEntrada != null })
    }

    @Test
    fun `un error de datos al cargar queda en el estado`() = runTest {
        stubsExitosos()
        coEvery { supervisorRepo.obtenerPerfil() } throws ErrorDeDatosException("Sin conexión")
        val vm = viewModel()

        advanceUntilIdle()

        assertEquals("Sin conexión", vm.estado.value.error)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun `guardar el registro activa y luego cierra el aviso`() = runTest {
        stubsExitosos()
        coEvery { asistenciaRepo.guardarRegistroDelDia(any()) } just Runs
        val vm = viewModel()
        advanceUntilIdle()

        vm.guardarRegistro()
        advanceUntilIdle()

        assertTrue(vm.estado.value.registroGuardado)
        assertFalse(vm.estado.value.guardando)
        coVerify { asistenciaRepo.guardarRegistroDelDia(DatosMockSupervisor.FECHA_HOY) }

        vm.cerrarAvisoGuardado()
        assertFalse(vm.estado.value.registroGuardado)
    }

    @Test
    fun `un fallo al guardar informa el error y se puede cerrar`() = runTest {
        stubsExitosos()
        coEvery { asistenciaRepo.guardarRegistroDelDia(any()) } throws ErrorDeDatosException("No se pudo guardar")
        val vm = viewModel()
        advanceUntilIdle()

        vm.guardarRegistro()
        advanceUntilIdle()

        assertEquals("No se pudo guardar", vm.estado.value.errorAlGuardar)
        assertFalse(vm.estado.value.guardando)

        vm.cerrarErrorAlGuardar()
        assertEquals(null, vm.estado.value.errorAlGuardar)
    }

    @Test
    fun `reintentar despues de un error carga los datos`() = runTest {
        stubsExitosos()
        coEvery { supervisorRepo.obtenerPerfil() } throws ErrorDeDatosException("Sin conexión")
        val vm = viewModel()
        advanceUntilIdle()

        coEvery { supervisorRepo.obtenerPerfil() } returns DatosMockSupervisor.supervisor
        vm.cargar()
        advanceUntilIdle()

        assertNotNull(vm.estado.value.supervisor)
        assertEquals(null, vm.estado.value.error)
    }
}