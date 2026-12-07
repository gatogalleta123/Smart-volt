package cl.smartvolt.smartvolt_api.service.validacion;

import cl.smartvolt.smartvolt_api.config.AsistenciaProperties;
import cl.smartvolt.smartvolt_api.exception.MarcaInvalidaException;
import cl.smartvolt.smartvolt_api.model.Faena;
import cl.smartvolt.smartvolt_api.model.enums.EstadoMarca;
import cl.smartvolt.smartvolt_api.model.enums.TipoIncidencia;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidadorUbicacionTest {

    private static final double LAT = -33.4475;
    private static final double LON = -70.6578;

    private final ValidadorUbicacion validador = new ValidadorUbicacion(
            new AsistenciaProperties(30, Duration.ofMinutes(5), Duration.ofDays(7), "America/Santiago"));

    private final Faena faena = Faena.builder()
            .id(1L).nombre("Faena Test").direccion("Dirección")
            .latCentro(LAT).lonCentro(LON).radioMetros(150.0)
            .build();

    @Test
    void marcaDentroDelPerimetroConBuenaPrecisionEsValida() {
        ResultadoUbicacion r = validador.evaluar(LAT, LON, 5f, false, faena);

        assertEquals(EstadoMarca.VALIDADA, r.estado());
        assertFalse(r.generaIncidencia());
    }

    @Test
    void esSimuladaNuloSeTrataComoNoSimulada() {
        assertEquals(EstadoMarca.VALIDADA, validador.evaluar(LAT, LON, 5f, null, faena).estado());
    }

    @Test
    void ubicacionSimuladaGeneraIncidenciaAunqueEsteDentro() {
        ResultadoUbicacion r = validador.evaluar(LAT, LON, 5f, true, faena);

        assertEquals(EstadoMarca.PENDIENTE, r.estado());
        assertEquals(TipoIncidencia.UBICACION_SIMULADA, r.incidencia());
    }

    @Test
    void simuladaTienePrioridadSobreSinLectura() {
        ResultadoUbicacion r = validador.evaluar(null, null, null, true, faena);

        assertEquals(TipoIncidencia.UBICACION_SIMULADA, r.incidencia());
    }

    @Test
    void sinCoordenadasGeneraSinLecturaDeUbicacion() {
        ResultadoUbicacion r = validador.evaluar(null, null, 5f, false, faena);

        assertEquals(TipoIncidencia.SIN_LECTURA_UBICACION, r.incidencia());
        assertEquals(EstadoMarca.PENDIENTE, r.estado());
    }

    @Test
    void precisionNoInformadaGeneraPrecisionInsuficiente() {
        ResultadoUbicacion r = validador.evaluar(LAT, LON, null, false, faena);

        assertEquals(TipoIncidencia.PRECISION_INSUFICIENTE, r.incidencia());
        assertNull(r.precisionMetros());
    }

    @Test
    void precisionSobreElMaximoEsInsuficienteYElLimiteExactoEsValido() {
        assertEquals(TipoIncidencia.PRECISION_INSUFICIENTE,
                validador.evaluar(LAT, LON, 31f, false, faena).incidencia());
        assertEquals(EstadoMarca.VALIDADA,
                validador.evaluar(LAT, LON, 30f, false, faena).estado());
    }

    @Test
    void marcaFueraDelPerimetroInformaLosMetrosQueExcedeElLimite() {
        // 0.003° de latitud ≈ 333.6 m del centro; el radio es 150 m => ≈ 184 m fuera
        ResultadoUbicacion r = validador.evaluar(LAT + 0.003, LON, 5f, false, faena);

        assertEquals(TipoIncidencia.UBICACION_FUERA_PERIMETRO, r.incidencia());
        assertTrue(r.distanciaMetros() >= 183 && r.distanciaMetros() <= 185,
                "distancia inesperada: " + r.distanciaMetros());
    }

    @Test
    void rechazaCoordenadasYPrecisionFueraDeRango() {
        assertBadRequest(() -> validador.evaluar(91.0, LON, 5f, false, faena));
        assertBadRequest(() -> validador.evaluar(LAT, 181.0, 5f, false, faena));
        assertBadRequest(() -> validador.evaluar(LAT, LON, -1f, false, faena));
        assertBadRequest(() -> validador.evaluar(Double.NaN, LON, 5f, false, faena));
    }

    private static void assertBadRequest(org.junit.jupiter.api.function.Executable accion) {
        MarcaInvalidaException e = assertThrows(MarcaInvalidaException.class, accion);
        assertEquals(HttpStatus.BAD_REQUEST, e.getEstado());
    }
}