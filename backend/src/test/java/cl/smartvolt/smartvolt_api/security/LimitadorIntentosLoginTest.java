package cl.smartvolt.smartvolt_api.security;

import cl.smartvolt.smartvolt_api.config.SesionProperties;
import cl.smartvolt.smartvolt_api.exception.DemasiadosIntentosException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LimitadorIntentosLoginTest {

    private static final String IP = "10.0.0.1";

    private RelojMutable reloj;
    private LimitadorIntentosLogin limitador;

    @BeforeEach
    void preparar() {
        reloj = new RelojMutable(Instant.parse("2026-12-06T12:00:00Z"));
        limitador = new LimitadorIntentosLogin(
                new SesionProperties(Duration.ofDays(7), 5, 30, Duration.ofMinutes(15), Duration.ofMinutes(15)),
                reloj);
    }

    private void fallar(String correo, String ip, int veces) {
        for (int i = 0; i < veces; i++) {
            limitador.registrarFallo(correo, ip);
        }
    }

    @Test
    void noBloqueaAntesDeAlcanzarElLimitePorCorreo() {
        fallar("ana@smartvolt.cl", IP, 4);

        assertDoesNotThrow(() -> limitador.verificar("ana@smartvolt.cl", IP));
    }

    @Test
    void bloqueaAlQuintoFalloPorCorreoYReportaLaEspera() {
        fallar("ana@smartvolt.cl", IP, 5);

        DemasiadosIntentosException e = assertThrows(DemasiadosIntentosException.class,
                () -> limitador.verificar("ana@smartvolt.cl", "10.9.9.9"));
        assertEquals(900, e.getSegundosEspera());
        assertTrue(e.getMessage().contains("15 minuto(s)"));
    }

    @Test
    void elCorreoSeNormalizaSinImportarMayusculasNiEspacios() {
        limitador.registrarFallo("Ana@SmartVolt.cl", IP);
        limitador.registrarFallo(" ana@smartvolt.cl ", IP);
        limitador.registrarFallo("ANA@smartvolt.cl", IP);
        limitador.registrarFallo("ana@smartvolt.cl", IP);
        limitador.registrarFallo("ana@SMARTVOLT.cl", IP);

        assertThrows(DemasiadosIntentosException.class,
                () -> limitador.verificar("ana@smartvolt.cl", "10.9.9.9"));
    }

    @Test
    void unBloqueoPorCorreoNoAfectaAOtrosCorreos() {
        fallar("ana@smartvolt.cl", IP, 5);

        assertDoesNotThrow(() -> limitador.verificar("luis@smartvolt.cl", "10.9.9.9"));
    }

    @Test
    void bloqueaPorIpAlLlegarAlLimiteAunqueLosCorreosSeanDistintos() {
        for (int i = 0; i < 30; i++) {
            limitador.registrarFallo("usuario" + i + "@smartvolt.cl", IP);
        }

        assertThrows(DemasiadosIntentosException.class,
                () -> limitador.verificar("otro@smartvolt.cl", IP));
    }

    @Test
    void elBloqueoExpiraTrasElTiempoConfigurado() {
        fallar("ana@smartvolt.cl", IP, 5);

        reloj.avanzar(Duration.ofMinutes(14));
        assertThrows(DemasiadosIntentosException.class, () -> limitador.verificar("ana@smartvolt.cl", IP));

        reloj.avanzar(Duration.ofMinutes(1));
        assertDoesNotThrow(() -> limitador.verificar("ana@smartvolt.cl", IP));
    }

    @Test
    void unNuevoFalloDuranteElBloqueoNoLoExtiende() {
        fallar("ana@smartvolt.cl", IP, 5);

        reloj.avanzar(Duration.ofMinutes(10));
        limitador.registrarFallo("ana@smartvolt.cl", IP);
        reloj.avanzar(Duration.ofMinutes(5));

        assertDoesNotThrow(() -> limitador.verificar("ana@smartvolt.cl", IP));
    }

    @Test
    void losFallosAntiguosFueraDeLaVentanaNoSeAcumulan() {
        fallar("ana@smartvolt.cl", IP, 4);

        reloj.avanzar(Duration.ofMinutes(16));
        limitador.registrarFallo("ana@smartvolt.cl", IP);

        assertDoesNotThrow(() -> limitador.verificar("ana@smartvolt.cl", IP));
    }

    @Test
    void unLoginExitosoReiniciaElContadorDelCorreo() {
        fallar("ana@smartvolt.cl", IP, 4);
        limitador.registrarExito("ana@smartvolt.cl");
        limitador.registrarFallo("ana@smartvolt.cl", IP);

        assertDoesNotThrow(() -> limitador.verificar("ana@smartvolt.cl", IP));
    }

    @Test
    void unLoginExitosoNoReiniciaElContadorDeLaIp() {
        for (int i = 0; i < 29; i++) {
            limitador.registrarFallo("usuario" + i + "@smartvolt.cl", IP);
        }
        limitador.registrarExito("usuario0@smartvolt.cl");
        limitador.registrarFallo("nuevo@smartvolt.cl", IP); // fallo n.º 30 de la IP

        assertThrows(DemasiadosIntentosException.class,
                () -> limitador.verificar("otro@smartvolt.cl", IP));
    }

    /** Reloj controlable para avanzar el tiempo sin dormir el test. */
    private static final class RelojMutable extends Clock {
        private Instant instante;

        RelojMutable(Instant inicial) {
            this.instante = inicial;
        }

        void avanzar(Duration d) {
            instante = instante.plus(d);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instante;
        }
    }
}