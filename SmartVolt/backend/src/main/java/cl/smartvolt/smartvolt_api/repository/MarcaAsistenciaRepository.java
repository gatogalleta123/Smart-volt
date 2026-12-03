package cl.smartvolt.smartvolt_api.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.smartvolt.smartvolt_api.model.MarcaAsistencia;
import cl.smartvolt.smartvolt_api.model.enums.EstadoMarca;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MarcaAsistenciaRepository extends JpaRepository<MarcaAsistencia, String> {

    // Lista todas las marcas de un trabajador ordenadas por fecha reciente
    List<MarcaAsistencia> findByTrabajadorIdOrderByFechaHoraDesc(Long trabajadorId);

    // Consulta marcas del trabajador en un rango de fechas (ej. mes en curso)
    List<MarcaAsistencia> findByTrabajadorIdAndFechaHoraBetweenOrderByFechaHoraDesc(
            Long trabajadorId, LocalDateTime inicio, LocalDateTime fin);

    // Lista marcas filtradas por estado (VALIDADA o PENDIENTE)
    List<MarcaAsistencia> findByTrabajadorIdAndEstadoOrderByFechaHoraDesc(Long trabajadorId, EstadoMarca estado);
}
