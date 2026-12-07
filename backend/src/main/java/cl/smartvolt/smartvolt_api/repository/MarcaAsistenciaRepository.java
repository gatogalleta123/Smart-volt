package cl.smartvolt.smartvolt_api.repository;


import cl.smartvolt.smartvolt_api.model.MarcaAsistencia;
import cl.smartvolt.smartvolt_api.model.enums.EstadoMarca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MarcaAsistenciaRepository extends JpaRepository<MarcaAsistencia, String> {

    List<MarcaAsistencia> findByTrabajadorIdOrderByFechaHoraDesc(Long trabajadorId);

    List<MarcaAsistencia> findByTrabajadorIdAndFechaHoraBetweenOrderByFechaHoraDesc(
            Long trabajadorId, LocalDateTime inicio, LocalDateTime fin);

    List<MarcaAsistencia> findByTrabajadorIdAndEstadoOrderByFechaHoraDesc(
            Long trabajadorId, EstadoMarca estado);

    List<MarcaAsistencia> findByTrabajadorFaenaIdAndFechaHoraBetweenOrderByFechaHoraDesc(
            Long faenaId, LocalDateTime inicio, LocalDateTime fin);
}
