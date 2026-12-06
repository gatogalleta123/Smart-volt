package cl.smartvolt.smartvolt_api.service;

import cl.smartvolt.smartvolt_api.model.enums.ResultadoAuditoria;
import cl.smartvolt.smartvolt_api.model.enums.RolUsuario;
import cl.smartvolt.smartvolt_api.model.enums.TipoEventoAuditoria;

/**
 * Registro de auditoría. Nunca lanza excepciones: si no se puede guardar, lo deja en el log
 * y la operación de negocio continúa.
 */
public interface AuditoriaService {

    /**
     * Registra un evento a nombre del usuario autenticado (tomado del JWT en el SecurityContext).
     * Los eventos OK dentro de una transacción se guardan solo si esta se confirma (commit).
     * Los FALLO se guardan de inmediato en una transacción independiente.
     *
     * @param objetivo recurso afectado, p. ej. "marca:<uuid>" (opcional)
     * @param detalle  texto breve, sin datos sensibles (opcional)
     */
    void registrar(TipoEventoAuditoria tipo, ResultadoAuditoria resultado, String objetivo, String detalle);

    /** Igual que registrar, pero con el actor indicado (login y otros casos sin JWT aún). */
    void registrarComo(TipoEventoAuditoria tipo, ResultadoAuditoria resultado,
                       Long actorId, RolUsuario actorRol, String objetivo, String detalle);

    /** Elimina los eventos más antiguos que la retención configurada. Devuelve cuántos borró. */
    int purgarAnteriores();
}