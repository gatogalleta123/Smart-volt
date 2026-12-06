package cl.smartvolt.smartvolt_api.security;

import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;

import java.time.Instant;

/** Datos de identidad extraídos de un token ya validado. */
public record TokenClaims(
        Long trabajadorId,
        RolUsuario rol,
        Long faenaId,
        String tokenId,
        Instant expiraEn) {

    /**
     * Faena a consultar: la solicitada si el cliente la indicó, o la del propio token.
     * Sustituye a los antiguos valores por defecto fijos (faenaId=1).
     */
    public Long faenaOPropia(Long faenaSolicitada) {
        return faenaSolicitada != null ? faenaSolicitada : faenaId;
    }
}