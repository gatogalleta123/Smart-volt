package cl.smartvolt.smartvolt_api.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.smartvolt.smartvolt_api.model.Trabajador;

import java.util.Optional;

@Repository
public interface TrabajadorRepository extends JpaRepository<Trabajador, Long> {
    Optional<Trabajador> findByCorreo(String correo);

    Optional<Trabajador> findByRut(String rut);
}