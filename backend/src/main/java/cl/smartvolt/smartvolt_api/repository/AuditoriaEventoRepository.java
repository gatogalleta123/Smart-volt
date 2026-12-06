package cl.smartvolt.smartvolt_api.repository;

import cl.smartvolt.smartvolt_api.model.AuditoriaEvento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface AuditoriaEventoRepository extends JpaRepository<AuditoriaEvento, Long> {

    @Modifying
    @Query("delete from AuditoriaEvento a where a.creadoEn < :limite")
    int eliminarAnterioresA(@Param("limite") LocalDateTime limite);
}