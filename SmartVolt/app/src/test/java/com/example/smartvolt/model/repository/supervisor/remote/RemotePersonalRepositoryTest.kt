package com.example.smartvolt.model.repository.supervisor.remote

import com.example.smartvolt.model.domain.EstadoMarca
import com.example.smartvolt.model.domain.TipoMarca
import com.example.smartvolt.model.remote.api.AsistenciaApiService
import com.example.smartvolt.model.remote.api.SupervisorApiService
import com.example.smartvolt.model.remote.dto.MarcaAsistenciaResponse
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response

class RemotePersonalRepositoryTest {

    private val supervisorApi = mockk<SupervisorApiService>()
    private val asistenciaApi = mockk<AsistenciaApiService>()
    private val repositorio = RemotePersonalRepository(supervisorApi, asistenciaApi)

    @Test
    fun `consulta el historial remoto y ordena las marcas desde la mas reciente`() = runTest {
        coEvery { asistenciaApi.obtenerMarcasPorTrabajador(42L) } returns Response.success(
            listOf(
                marca(id = "salida", fechaHora = "2026-12-06T18:15:00", tipo = TipoMarca.SALIDA),
                marca(id = "entrada", fechaHora = "2026-12-07T08:00:00", tipo = TipoMarca.ENTRADA)
            )
        )

        val marcas = repositorio.obtenerMarcasDeTrabajador("42")

        assertEquals(listOf("entrada", "salida"), marcas.map { it.marca.id })
        assertEquals("2026-12-07", marcas.first().fechaIso)
        assertEquals("08:00", marcas.first().marca.hora)
        assertEquals("Camila Soto", marcas.first().trabajadorNombre)
    }

    private fun marca(id: String, fechaHora: String, tipo: TipoMarca) = MarcaAsistenciaResponse(
        id = id,
        trabajadorId = 42L,
        nombreTrabajador = "Camila Soto",
        tipo = tipo,
        tipoDisplay = tipo.name,
        estado = EstadoMarca.VALIDADA,
        fechaHora = fechaHora,
        ubicacionFaena = "Faena Norte",
        latitud = -33.45,
        longitud = -70.66,
        precisionMetros = 8f,
        esSimulada = false,
        creadoEn = fechaHora
    )
}
