package cl.smartvolt.smartvolt_api.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.smartvolt.smartvolt_api.model.AvisoFaena;

import java.util.List;

@Repository
public interface AvisoFaenaRepository extends JpaRepository<AvisoFaena, Long> {

    List<AvisoFaena> findByFaenaIdOrderByCreadoEnDesc(Long faenaId);
}