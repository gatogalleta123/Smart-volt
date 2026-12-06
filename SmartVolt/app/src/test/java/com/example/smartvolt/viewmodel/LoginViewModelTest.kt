package com.example.smartvolt.viewmodel

import com.example.smartvolt.model.domain.RolUsuario
import com.example.smartvolt.model.domain.SesionUsuario
import com.example.smartvolt.model.local.preferences.PreferenciasSesion
import com.example.smartvolt.model.navigation.Destinos
import com.example.smartvolt.model.navigation.destinoInicial
import com.example.smartvolt.model.repository.auth.AuthRepository
import com.example.smartvolt.model.repository.auth.CredencialesInvalidasException
import com.example.smartvolt.model.repository.auth.mock.MockAuthRepository
import com.example.smartvolt.model.repository.supervisor.ErrorDeDatosException
import com.example.smartvolt.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val preferencias = mockk<PreferenciasSesion>(relaxed = true)
    private val auth = mockk<AuthRepository>()

    private fun viewModel() = LoginViewModel(preferencias, auth)

    private val sesionSupervisor =
        SesionUsuario("supervisor@smartvolt.cl", "Andrés Morales", RolUsuario.SUPERVISOR, 1L)

    @Test
    fun `formato invalido marca los campos y no consulta al repositorio`() = runTest {
        val vm = viewModel()

        vm.iniciarSesion("correo-sin-arroba", "abc")

        val estado = vm.estado.value
        assertTrue(estado.correoInvalido)
        assertTrue(estado.passInvalida)
        assertTrue(estado.mensajes.isNotEmpty())
        coVerify(exactly = 0) { auth.iniciarSesion(any(), any()) }
    }

    @Test
    fun `credenciales incorrectas muestran el error y no guardan sesion`() = runTest {
        coEvery { auth.iniciarSesion(any(), any()) } throws CredencialesInvalidasException()
        val vm = viewModel()

        vm.iniciarSesion("supervisor@smartvolt.cl", "Otra#12345")
        advanceUntilIdle()

        val estado = vm.estado.value
        assertFalse(estado.cargando)
        assertTrue(estado.correoInvalido && estado.passInvalida)
        assertEquals(listOf("Correo o contraseña incorrectos."), estado.mensajes)
        assertNull(estado.rolAutenticado)
        coVerify(exactly = 0) { preferencias.guardarSesion(any()) }
    }

    @Test
    fun `login correcto guarda la sesion y expone el rol`() = runTest {
        coEvery { auth.iniciarSesion("supervisor@smartvolt.cl", "Super#1234") } returns sesionSupervisor
        val vm = viewModel()

        vm.iniciarSesion("supervisor@smartvolt.cl", "Super#1234")
        advanceUntilIdle()

        assertEquals(RolUsuario.SUPERVISOR, vm.estado.value.rolAutenticado)
        assertFalse(vm.estado.value.cargando)
        coVerify { preferencias.guardarSesion(sesionSupervisor) }
    }

    @Test
    fun `navegacionConsumida limpia el rol autenticado`() = runTest {
        coEvery { auth.iniciarSesion(any(), any()) } returns sesionSupervisor
        val vm = viewModel()
        vm.iniciarSesion("supervisor@smartvolt.cl", "Super#1234")
        advanceUntilIdle()

        vm.navegacionConsumida()

        assertNull(vm.estado.value.rolAutenticado)
    }

    @Test
    fun `login administrador guarda la sesion y habilita su destino`() = runTest {
        coEvery { auth.iniciarSesion(any(), any()) } returns
                SesionUsuario("admin@smartvolt.cl", "Admin", RolUsuario.ADMINISTRADOR, 9L)
        val vm = viewModel()

        vm.iniciarSesion("admin@smartvolt.cl", "Admin#1234")
        advanceUntilIdle()

        assertTrue(vm.estado.value.mensajes.isEmpty())
        assertEquals(RolUsuario.ADMINISTRADOR, vm.estado.value.rolAutenticado)
        assertEquals(Destinos.HomeAdmin, RolUsuario.ADMINISTRADOR.destinoInicial())
        coVerify { preferencias.guardarSesion(any()) }
    }

    @Test
    fun `cuenta mock de administrador autentica con el rol correcto`() = runTest {
        val sesion = MockAuthRepository().iniciarSesion("admin@smartvolt.cl", "Admin#1234")

        assertEquals(RolUsuario.ADMINISTRADOR, sesion.rol)
        assertEquals(Destinos.HomeAdmin, sesion.rol.destinoInicial())
    }

    @Test
    fun `un error de datos muestra su mensaje sin marcar los campos`() = runTest {
        coEvery { auth.iniciarSesion(any(), any()) } throws ErrorDeDatosException("Servidor no disponible")
        val vm = viewModel()

        vm.iniciarSesion("supervisor@smartvolt.cl", "Super#1234")
        advanceUntilIdle()

        assertEquals(listOf("Servidor no disponible"), vm.estado.value.mensajes)
        assertFalse(vm.estado.value.correoInvalido)
    }

    @Test
    fun `cerrarErrores vacia los mensajes`() = runTest {
        val vm = viewModel()
        vm.iniciarSesion("x", "y")

        vm.cerrarErrores()

        assertTrue(vm.estado.value.mensajes.isEmpty())
    }
}