package cl.smartvolt.smartvolt_api.repository;

import cl.smartvolt.smartvolt_api.model.Faena;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FaenaRepository extends JpaRepository<Faena, Long> {

    Optional<Faena> findByNombre(String nombre);

    boolean existsByNombre(String nombre);
}
