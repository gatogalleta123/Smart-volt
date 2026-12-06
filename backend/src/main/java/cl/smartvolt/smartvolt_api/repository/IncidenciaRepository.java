package cl.smartvolt.smartvolt_api.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.smartvolt.smartvolt_api.model.Incidencia;
import cl.smartvolt.smartvolt_api.model.enums.EstadoIncidencia;

import java.util.List;

@Repository
public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {

    List<Incidencia> findByTrabajadorFaenaIdAndEstadoOrderByCreadoEnDesc(Long faenaId, EstadoIncidencia estado);

    List<Incidencia> findByTrabajadorFaenaIdOrderByCreadoEnDesc(Long faenaId);

    List<Incidencia> findByTrabajadorIdOrderByCreadoEnDesc(Long trabajadorId);

    long countByTrabajadorFaenaIdAndEstado(Long faenaId, EstadoIncidencia estado);
}
