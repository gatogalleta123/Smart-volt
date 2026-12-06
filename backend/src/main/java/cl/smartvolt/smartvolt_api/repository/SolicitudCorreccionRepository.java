package cl.smartvolt.smartvolt_api.repository;

import cl.smartvolt.smartvolt_api.model.SolicitudCorreccion;
import cl.smartvolt.smartvolt_api.model.enums.EstadoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SolicitudCorreccionRepository extends JpaRepository<SolicitudCorreccion, Long> {

    long countByEstado(EstadoSolicitud estado);
}
