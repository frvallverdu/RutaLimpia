package cl.duoc.flotaMS.repository;

import cl.duoc.flotaMS.model.Camion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CamionRepository extends JpaRepository<Camion, Long> {
    boolean existsByPatente(String patente);
}