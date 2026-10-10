package cl.duoc.autenticacionMS.repository;

import cl.duoc.autenticacionMS.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolRepository extends JpaRepository<Rol, Long> {
}