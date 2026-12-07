package cl.smartvolt.smartvolt_api.service.validacion;

import cl.smartvolt.smartvolt_api.config.AsistenciaProperties;
import cl.smartvolt.smartvolt_api.exception.MarcaInvalidaException;
import cl.smartvolt.smartvolt_api.model.MarcaAsistencia;
import cl.smartvolt.smartvolt_api.model.enums.TipoMarca;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.http.HttpStatus;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static cl.smartvolt.smartvolt_api.model.enums.TipoMarca.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidadorTemporalTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 6, 12, 0);

    private final ValidadorTemporal validador = new ValidadorTemporal(
            new AsistenciaProperties(30, Duration.ofMinutes(5), Duration.ofDays(7), "America/Santiago"),
            Clock.fixed(Instant.parse("2026-12-06T12:00:00Z"), ZoneOffset.UTC));

    // ---------- Fecha ----------

    @Test
    void aceptaFechaActualYFuturoDentroDeLaTolerancia() {
        assertDoesNotThrow(() -> validador.validarFecha(AHORA));
        assertDoesNotThrow(() -> validador.validarFecha(AHORA.plusMinutes(4)));
    }

    @Test
    void rechazaFechaFuturaFueraDeLaTolerancia() {
        assertEstado(HttpStatus.UNPROCESSABLE_ENTITY, () -> validador.validarFecha(AHORA.plusMinutes(6)));
    }

    @Test
    void aceptaMarcaDeExactamenteSieteDiasYRechazaMasAntigua() {
        assertDoesNotThrow(() -> validador.validarFecha(AHORA.minusDays(7)));
        assertEstado(HttpStatus.UNPROCESSABLE_ENTITY,
                () -> validador.validarFecha(AHORA.minusDays(7).minusMinutes(1)));
    }

    // ---------- Secuencia ----------

    private static final Map<TipoMarca, Set<TipoMarca>> PERMITIDAS = Map.of(
            ENTRADA, EnumSet.of(ENTRADA_COLACION, SALIDA),
            ENTRADA_COLACION, EnumSet.of(SALIDA_COLACION),
            SALIDA_COLACION, EnumSet.of(SALIDA),
            SALIDA, EnumSet.of(ENTRADA_HORAS_EXTRA),
            ENTRADA_HORAS_EXTRA, EnumSet.of(SALIDA_HORAS_EXTRA),
            SALIDA_HORAS_EXTRA, EnumSet.noneOf(TipoMarca.class));

    @Test
    void laPrimeraMarcaDelDiaDebeSerEntrada() {
        assertDoesNotThrow(() -> validador.validarSecuencia(null, ENTRADA, AHORA));
        for (TipoMarca tipo : TipoMarca.values()) {
            if (tipo != ENTRADA) {
                assertEstado(HttpStatus.CONFLICT, () -> validador.validarSecuencia(null, tipo, AHORA));
            }
        }
    }

    @Test
    void matrizCompletaDeTransicionesPermitidas() {
        for (TipoMarca anterior : TipoMarca.values()) {
            MarcaAsistencia ultima = marca(anterior, AHORA.minusHours(1));
            for (TipoMarca nuevo : TipoMarca.values()) {
                Executable accion = () -> validador.validarSecuencia(ultima, nuevo, AHORA);
                if (PERMITIDAS.get(anterior).contains(nuevo)) {
                    assertDoesNotThrow(accion, anterior + " -> " + nuevo + " debería permitirse");
                } else {
                    assertEstado(HttpStatus.CONFLICT, accion);
                }
            }
        }
    }

    @Test
    void rechazaUnaMarcaAnteriorALaUltimaRegistrada() {
        MarcaAsistencia ultima = marca(ENTRADA, AHORA);
        assertEstado(HttpStatus.CONFLICT,
                () -> validador.validarSecuencia(ultima, SALIDA, AHORA.minusMinutes(1)));
    }

    private static MarcaAsistencia marca(TipoMarca tipo, LocalDateTime fechaHora) {
        return MarcaAsistencia.builder().tipo(tipo).fechaHora(fechaHora).build();
    }

    private static void assertEstado(HttpStatus esperado, Executable accion) {
        MarcaInvalidaException e = assertThrows(MarcaInvalidaException.class, accion);
        assertEquals(esperado, e.getEstado());
    }
}