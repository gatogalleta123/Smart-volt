package cl.smartvolt.smartvolt_api.service;

import cl.smartvolt.smartvolt_api.model.Trabajador;

public interface RefreshTokenService {

    /** Resultado de rotar: el trabajador dueño de la sesión y el nuevo refresh token (en claro). */
    record ResultadoRotacion(Trabajador trabajador, String refreshToken) {
    }

    /** Abre una sesión nueva (familia nueva) y devuelve el refresh token en claro. Solo se entrega una vez. */
    String emitir(Trabajador trabajador);

    /**
     * Canjea un refresh token por otro nuevo (rotación).
     * Lanza TokenInvalidoException si no existe, expiró, la cuenta está inactiva o fue reutilizado
     * (en ese caso se revoca toda la familia).
     */
    ResultadoRotacion rotar(String refreshToken);

    /** Revoca la sesión (toda la familia) a la que pertenece el token. No falla si el token no existe. */
    void revocar(String refreshToken);

    /**
     * Revoca todas las sesiones vigentes de un usuario (por ejemplo, al desactivar su cuenta).
     * Devuelve cuántos refresh tokens se revocaron.
     */
    int revocarTodosDelUsuario(Long trabajadorId);

    /** Elimina los tokens vencidos. Devuelve cuántos borró. */
    int purgarExpirados();
}