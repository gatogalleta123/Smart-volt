package com.example.smartvolt.model.repository

import com.example.smartvolt.model.domain.EstadoMarca
import com.example.smartvolt.model.domain.TipoMarca
import com.example.smartvolt.model.local.dao.MarcaDao
import com.example.smartvolt.model.local.entity.MarcaEntity
import com.example.smartvolt.model.remote.api.AsistenciaApiService
import com.example.smartvolt.model.remote.dto.MarcaAsistenciaResponse
import com.example.smartvolt.model.remote.dto.RegistrarMarcaRequest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException
import io.mockk.every
import java.time.LocalDateTime

class MarcaRepositoryTest {

    private val dao = mockk<MarcaDao>(relaxUnitFun = true)
    private val api = mockk<AsistenciaApiService>()

    private fun repositorio(haySesion: Boolean = true) =
        MarcaRepository(dao = dao, haySesion = { haySesion }, api = api)

    private fun entidad(id: String) = MarcaEntity(
        id = id,
        tipo = TipoMarca.ENTRADA,
        hora = "08:30",
        fecha = "3 de diciembre",
        ubicacionFaena = "Faena Los Aromos",
        estado = EstadoMarca.PENDIENTE,
        sincronizada = false,
        creadoEn = 1_764_750_000_000L
    )

    private fun exito(id: String = "a") = Response.success(
        MarcaAsistenciaResponse(
            id = id,
            trabajadorId = 7L,
            nombreTrabajador = "Trabajador",
            tipo = TipoMarca.ENTRADA,
            tipoDisplay = "Entrada",
            estado = EstadoMarca.VALIDADA,
            fechaHora = LocalDateTime.now().toString(),
            ubicacionFaena = "Faena Los Aromos",
            latitud = null,
            longitud = null,
            precisionMetros = null,
            esSimulada = false,
            creadoEn = LocalDateTime.now().toString()
        )
    )

    /** Respuesta rechazada por el servidor (HTTP 500), simulada sin depender de OkHttp. */
    private fun errorHttp500() = mockk<Response<MarcaAsistenciaResponse>> {
        every { isSuccessful } returns false
        every { code() } returns 500
    }

    @Test
    fun `sin sesion no consulta ni envia marcas`() = runTest {
        val resultado = repositorio(haySesion = false).sincronizarPendientes()

        assertTrue(resultado.sinSesion)
        coVerify(exactly = 0) { dao.pendientesDeSincronizar() }
        coVerify(exactly = 0) { api.registrarMarca(any()) }
    }

    @Test
    fun `sin marcas pendientes no llama a la api`() = runTest {
        coEvery { dao.pendientesDeSincronizar() } returns emptyList()

        val resultado = repositorio().sincronizarPendientes()

        assertEquals(0, resultado.enviadas)
        assertFalse(resultado.sinConexion)
        coVerify(exactly = 0) { api.registrarMarca(any()) }
    }

    @Test
    fun `sincroniza un lote y conserva el estado calculado por el servidor`() = runTest {
        val lote = slot<List<RegistrarMarcaRequest>>()
        coEvery { dao.pendientesDeSincronizar() } returns listOf(entidad("a"), entidad("b"))
        coEvery { api.sincronizarLote(capture(lote)) } returns Response.success(
            listOf(exito("a").body()!!, exito("b").body()!!)
        )

        val resultado = repositorio().sincronizarPendientes()

        assertEquals(2, resultado.enviadas)
        assertEquals(listOf("a", "b"), lote.captured.map { it.id })
        coVerify(exactly = 1) { api.sincronizarLote(any()) }
        coVerify(exactly = 0) { api.registrarMarca(any()) }
        coVerify { dao.marcarComoSincronizada("a", EstadoMarca.VALIDADA) }
        coVerify { dao.marcarComoSincronizada("b", EstadoMarca.VALIDADA) }
    }

    @Test
    fun `lote rechazado conserva todas las marcas pendientes`() = runTest {
        coEvery { dao.pendientesDeSincronizar() } returns listOf(entidad("a"), entidad("b"))
        coEvery { api.sincronizarLote(any()) } returns mockk {
            every { isSuccessful } returns false
            every { code() } returns 422
        }

        val resultado = repositorio().sincronizarPendientes()

        assertEquals(0, resultado.enviadas)
        assertEquals(2, resultado.rechazadas)
        assertEquals(422, resultado.codigoHttp)
        coVerify(exactly = 0) { dao.marcarComoSincronizada(any(), any()) }
    }

    @Test
    fun `respuesta 500 cuenta como rechazada y deja la marca pendiente`() = runTest {
        coEvery { dao.pendientesDeSincronizar() } returns listOf(entidad("a"))
        coEvery { api.registrarMarca(any()) } returns errorHttp500()
        val resultado = repositorio().sincronizarPendientes()

        assertEquals(0, resultado.enviadas)
        assertEquals(1, resultado.rechazadas)
        assertEquals(500, resultado.codigoHttp)
        coVerify(exactly = 0) { dao.marcarComoSincronizada(any(), any()) }
    }

    @Test
    fun `respuesta exitosa sin cuerpo no marca asistencia como sincronizada`() = runTest {
        coEvery { dao.pendientesDeSincronizar() } returns listOf(entidad("a"))
        coEvery { api.registrarMarca(any()) } returns Response.success<MarcaAsistenciaResponse>(null)

        val resultado = repositorio().sincronizarPendientes()

        assertTrue(resultado.respuestaInesperada)
        coVerify(exactly = 0) { dao.marcarComoSincronizada(any(), any()) }
    }

    @Test
    fun `sin red se detiene en la primera marca`() = runTest {
        coEvery { dao.pendientesDeSincronizar() } returns listOf(entidad("a"), entidad("b"))
        coEvery { api.registrarMarca(any()) } throws IOException("sin red")

        val resultado = repositorio().sincronizarPendientes()

        assertTrue(resultado.sinConexion)
        assertEquals(0, resultado.enviadas)
        coVerify(exactly = 1) { api.registrarMarca(any()) }
        coVerify(exactly = 0) { dao.marcarComoSincronizada(any(), any()) }
    }

    @Test
    fun `una marca nueva se guarda localmente como pendiente`() = runTest {
        val guardada = slot<MarcaEntity>()
        coEvery { dao.insertar(capture(guardada)) } returns Unit

        val marca = repositorio().registrarMarcaLocal(
            tipo = TipoMarca.SALIDA,
            hora = "17:30",
            fecha = "3 de diciembre",
            ubicacionFaena = "Faena Los Aromos"
        )

        assertEquals(EstadoMarca.PENDIENTE, marca.estado)
        assertFalse(guardada.captured.sincronizada)
        assertEquals(TipoMarca.SALIDA, guardada.captured.tipo)
        assertEquals(marca.id, guardada.captured.id)
        assertTrue(marca.id.isNotBlank())
    }
}
