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
}