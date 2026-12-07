package com.example.smartvolt.viewmodel

import com.example.smartvolt.model.remote.api.AvisoApiService
import com.example.smartvolt.model.remote.dto.AvisoResponse
import com.example.smartvolt.model.remote.dto.CrearAvisoRequest
import com.example.smartvolt.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import retrofit2.Response

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class AvisosSupervisorViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val api = mockk<AvisoApiService>()

    private fun aviso(id: Long = 1L) = AvisoResponse(
        id = id,
        faenaId = 12L,
        titulo = "Cambio de turno",
        mensaje = "El cambio será a las 18:00.",
        categoria = "GENERAL",
        autorNombre = "Supervisor",
        leido = false,
        creadoEn = "2026-01-01T10:00:00"
    )

    @Test
    fun `carga los avisos de la faena activa`() = runTest {
        coEvery { api.obtenerAvisosPorFaena(12L) } returns Response.success(listOf(aviso()))
        val viewModel = AvisosSupervisorViewModel(api = api, obtenerFaenaId = { 12L })

        advanceUntilIdle()

        assertFalse(viewModel.estado.value.cargando)
        assertEquals(listOf(aviso()), viewModel.estado.value.avisos)
    }

    @Test
    fun `publica el aviso para la faena y actualiza la lista`() = runTest {
        coEvery { api.obtenerAvisosPorFaena(12L) } returns Response.success(emptyList())
        val solicitud = slot<CrearAvisoRequest>()
        coEvery { api.crearAviso(capture(solicitud)) } returns Response.success(aviso())
        val viewModel = AvisosSupervisorViewModel(api = api, obtenerFaenaId = { 12L })
        advanceUntilIdle()

        viewModel.abrirFormulario()
        viewModel.cambiarTitulo(" Cambio de turno ")
        viewModel.cambiarMensaje(" El cambio será a las 18:00. ")
        viewModel.enviar()
        advanceUntilIdle()

        assertEquals(12L, solicitud.captured.faenaId)
        assertEquals("Cambio de turno", solicitud.captured.titulo)
        assertEquals("El cambio será a las 18:00.", solicitud.captured.mensaje)
        assertEquals(listOf(aviso()), viewModel.estado.value.avisos)
        assertFalse(viewModel.estado.value.guardando)
        coVerify(exactly = 1) { api.crearAviso(any()) }
    }
}
