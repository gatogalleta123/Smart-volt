package cl.smartvolt.smartvolt_api.model.enums;

import lombok.Getter;

@Getter
public enum EstadoMarcaAdmin {
    VALIDADA("Validada", "✓"),
    MANUAL("Manual", "✓"),
    PENDIENTE("Pendiente", "!"),
    SIN_ENTRADA("Sin entrada", "✗"),
    SIN_REGISTRAR("Sin registrar", "✗"),
    ANULADA("Anulada", "✗");

    private final String etiqueta;
    private final String simbolo;

    EstadoMarcaAdmin(String etiqueta, String simbolo) {
        this.etiqueta = etiqueta;
        this.simbolo = simbolo;
    }
}
