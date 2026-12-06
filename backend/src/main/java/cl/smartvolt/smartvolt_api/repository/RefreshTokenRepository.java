package cl.smartvolt.smartvolt_api.repository;

import cl.smartvolt.smartvolt_api.model.RefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    /** Bloquea la fila: dos renovaciones simultáneas con el mismo token no pueden pasar a la vez. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from RefreshToken r where r.tokenHash = :hash")
    Optional<RefreshToken> buscarParaRotar(@Param("hash") String hash);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update RefreshToken r set r.revocadoEn = :ahora "
            + "where r.familiaId = :familia and r.revocadoEn is null")
    int revocarFamilia(@Param("familia") String familiaId, @Param("ahora") LocalDateTime ahora);

    /**
     * Revoca todos los tokens vigentes de un usuario (todas sus sesiones y dispositivos).
     * Sin clearAutomatically a propósito: se llama dentro de la transacción que desactiva al
     * usuario, y limpiar el contexto dejaría sus entidades (Trabajador y su Faena LAZY)
     * desconectadas justo antes de mapearlas a DTO.
     */
    @Modifying
    @Query("update RefreshToken r set r.revocadoEn = :ahora "
            + "where r.trabajador.id = :trabajadorId and r.revocadoEn is null")
    int revocarTodosDelUsuario(@Param("trabajadorId") Long trabajadorId,
                               @Param("ahora") LocalDateTime ahora);

    @Modifying
    @Query("delete from RefreshToken r where r.expiraEn < :limite")
    int eliminarExpirados(@Param("limite") LocalDateTime limite);
}