package cl.smartvolt.smartvolt_api.repository;


import cl.smartvolt.smartvolt_api.model.Trabajador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrabajadorRepository extends JpaRepository<Trabajador, Long> {

    Optional<Trabajador> findByCorreo(String correo);

    Optional<Trabajador> findByRut(String rut);

    List<Trabajador> findByFaenaIdAndActivoTrue(Long faenaId);

    List<Trabajador> findByFaenaId(Long faenaId);
}