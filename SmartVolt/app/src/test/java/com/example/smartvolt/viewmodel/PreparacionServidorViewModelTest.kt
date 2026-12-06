package com.example.smartvolt.viewmodel

import com.example.smartvolt.model.domain.RolUsuario
import com.example.smartvolt.model.domain.SesionUsuario
import com.example.smartvolt.model.local.preferences.PreferenciasSesion
import com.example.smartvolt.model.navigation.Destinos
import com.example.smartvolt.model.remote.SesionAutenticada
import com.example.smartvolt.model.repository.health.HealthRepository
import com.example.smartvolt.model.repository.health.ResultadoDisponibilidad
import com.example.smartvolt.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PreparacionServidorViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val preferencias = mockk<PreferenciasSesion>(relaxed = true)
    private val healthRepository = mockk<HealthRepository>()

    @Test
    fun `servicio disponible navega al destino de la sesion existente`() = runTest {
        val sesion = SesionUsuario(
            correo = "supervisor@smartvolt.cl",
            nombre = "Supervisor",
            rol = RolUsuario.SUPERVISOR,
            trabajadorId = 1L
        )
        every { preferencias.sesion } returns flowOf(sesion)
        coEvery { healthRepository.comprobarDisponibilidad() } returns
            ResultadoDisponibilidad.Disponible

        val viewModel = PreparacionServidorViewModel(preferencias, healthRepository)
        runCurrent()

        assertEquals(Destinos.HomeSupervisor.ruta, viewModel.estado.value.destino)
        assertEquals(sesion, SesionAutenticada.actual)
        coVerify(exactly = 1) { healthRepository.comprobarDisponibilidad() }
    }

    @Test
    fun `servicio temporalmente no disponible se vuelve a consultar tras cinco segundos`() = runTest {
        every { preferencias.sesion } returns flowOf(null)
        coEvery { healthRepository.comprobarDisponibilidad() } returnsMany listOf(
            ResultadoDisponibilidad.TemporalmenteNoDisponible,
            ResultadoDisponibilidad.Disponible
        )

        val viewModel = PreparacionServidorViewModel(preferencias, healthRepository)
        runCurrent()

        assertEquals(FasePreparacion.ESPERANDO, viewModel.estado.value.fase)
        coVerify(exactly = 1) { healthRepository.comprobarDisponibilidad() }

        advanceTimeBy(5_000)
        runCurrent()

        assertEquals(Destinos.Login.ruta, viewModel.estado.value.destino)
        coVerify(exactly = 2) { healthRepository.comprobarDisponibilidad() }
    }

    @Test
    fun `error inesperado permite reintentar manualmente`() = runTest {
        every { preferencias.sesion } returns flowOf(null)
        coEvery { healthRepository.comprobarDisponibilidad() } returnsMany listOf(
            ResultadoDisponibilidad.Error("Error HTTP"),
            ResultadoDisponibilidad.Disponible
        )

        val viewModel = PreparacionServidorViewModel(preferencias, healthRepository)
        runCurrent()

        assertEquals(FasePreparacion.ERROR, viewModel.estado.value.fase)
        assertEquals(false, viewModel.estado.value.cargando)

        viewModel.reintentar()
        runCurrent()

        assertEquals(Destinos.Login.ruta, viewModel.estado.value.destino)
        coVerify(exactly = 2) { healthRepository.comprobarDisponibilidad() }
    }
}
