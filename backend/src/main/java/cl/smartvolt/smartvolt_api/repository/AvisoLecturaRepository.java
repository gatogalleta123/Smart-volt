package cl.smartvolt.smartvolt_api.repository;

import cl.smartvolt.smartvolt_api.model.AvisoLectura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface AvisoLecturaRepository extends JpaRepository<AvisoLectura, Long> {
    boolean existsByAvisoIdAndTrabajadorId(Long avisoId, Long trabajadorId);
    List<AvisoLectura> findByAvisoIdInAndTrabajadorId(Collection<Long> avisoIds, Long trabajadorId);
}
