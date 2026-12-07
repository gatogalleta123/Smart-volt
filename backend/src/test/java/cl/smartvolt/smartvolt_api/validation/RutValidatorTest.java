package cl.smartvolt.smartvolt_api.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RutValidatorTest {

    private final RutValidator validador = new RutValidator();

    private boolean valido(String rut) {
        return validador.isValid(rut, null);
    }

    @Test
    void aceptaRutConDigitoVerificadorNumerico() {
        assertTrue(valido("11.111.111-1"));
        assertTrue(valido("12.345.678-5"));
    }

    @Test
    void aceptaDigitoK_enMayusculaYMinuscula() {
        assertTrue(valido("40.000.000-K"));
        assertTrue(valido("40.000.000-k"));
    }

    @Test
    void aceptaDigitoCero() {
        assertTrue(valido("31.000.000-0"));
    }

    @Test
    void aceptaRutSinPuntosYConOSinGuion() {
        assertTrue(valido("11111111-1"));
        assertTrue(valido("40000000K"));
    }

    @Test
    void rechazaDigitoVerificadorIncorrecto() {
        assertFalse(valido("11.111.111-2"));
        assertFalse(valido("40.000.000-0"));
    }

    @Test
    void nuloYVacioSeDejanALaValidacionNotBlank() {
        assertTrue(valido(null));
        assertTrue(valido(""));
        assertTrue(valido("   "));
    }

    @Test
    void rechazaCaracteresInvalidosYTextoInyectado() {
        assertFalse(valido("abc"));
        assertFalse(valido("11.111.111-1; DROP TABLE"));
    }

    @Test
    void rechazaLargosFueraDeRango() {
        assertFalse(valido("1-9"));
        assertFalse(valido("111.111.111.111-1"));
    }

    @Test
    void rechazaKEnElCuerpo() {
        assertFalse(valido("1K.111.111-1"));
    }
}