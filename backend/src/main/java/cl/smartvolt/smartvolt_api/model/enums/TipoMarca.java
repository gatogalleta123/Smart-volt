package cl.smartvolt.smartvolt_api.model.enums;

import lombok.Getter;

@Getter
public enum TipoMarca {
    ENTRADA("Marca de entrada"),
    SALIDA("Marca de salida"),
    ENTRADA_COLACION("Inicio de colación"),
    SALIDA_COLACION("Término de colación"),
    ENTRADA_HORAS_EXTRA("Inicio horas extra"),
    SALIDA_HORAS_EXTRA("Término horas extra");

    private final String tituloDisplay;

    TipoMarca(String tituloDisplay) {
        this.tituloDisplay = tituloDisplay;
    }
}