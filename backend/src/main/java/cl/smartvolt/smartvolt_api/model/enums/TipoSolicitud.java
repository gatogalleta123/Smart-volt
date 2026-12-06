package cl.smartvolt.smartvolt_api.model.enums;

import lombok.Getter;

@Getter
public enum TipoSolicitud {
    OLVIDO_SALIDA("Olvido de salida"),
    MARCA_INDEBIDA("Marca indebida");

    private final String etiqueta;

    TipoSolicitud(String etiqueta) {
        this.etiqueta = etiqueta;
    }
}
