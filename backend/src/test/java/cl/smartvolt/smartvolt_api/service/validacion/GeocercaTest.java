package cl.smartvolt.smartvolt_api.service.validacion;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GeocercaTest {

    @Test
    void mismaCoordenadaTieneDistanciaCero() {
        assertEquals(0.0, Geocerca.distanciaMetros(-33.4475, -70.6578, -33.4475, -70.6578), 0.001);
    }

    @Test
    void unaMilesimaDeGradoDeLatitudSonUnos111Metros() {
        double d = Geocerca.distanciaMetros(-33.4475, -70.6578, -33.4465, -70.6578);
        assertEquals(111.2, d, 0.5);
    }

    @Test
    void laDistanciaEsSimetrica() {
        double ida = Geocerca.distanciaMetros(-33.4475, -70.6578, -33.2845, -70.7182);
        double vuelta = Geocerca.distanciaMetros(-33.2845, -70.7182, -33.4475, -70.6578);
        assertEquals(ida, vuelta, 0.001);
    }
}