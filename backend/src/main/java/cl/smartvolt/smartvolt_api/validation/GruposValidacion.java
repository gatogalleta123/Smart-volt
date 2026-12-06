package cl.smartvolt.smartvolt_api.validation;

import jakarta.validation.groups.Default;

/** Grupos de validación. "Creacion" incluye todas las reglas por defecto más las exclusivas de crear. */
public final class GruposValidacion {

    private GruposValidacion() {
    }

    public interface Creacion extends Default {
    }
}