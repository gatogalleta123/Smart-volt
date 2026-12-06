package cl.smartvolt.smartvolt_api.model.enums;

import lombok.Getter;

@Getter
public enum TipoIncidencia {
    MARCA_SIN_VALIDACION("Marca pendiente de validación", CategoriaIncidencia.VALIDACION),
    UBICACION_FUERA_PERIMETRO("Ubicación fuera del perímetro", CategoriaIncidencia.UBICACION),
    UBICACION_SIMULADA("Ubicación simulada", CategoriaIncidencia.UBICACION),
    PRECISION_INSUFICIENTE("Precisión de ubicación insuficiente", CategoriaIncidencia.UBICACION),
    SIN_LECTURA_UBICACION("Sin lectura de ubicación", CategoriaIncidencia.UBICACION);

    private final String titulo;
    private final CategoriaIncidencia categoria;

    TipoIncidencia(String titulo, CategoriaIncidencia categoria) {
        this.titulo = titulo;
        this.categoria = categoria;
    }
}