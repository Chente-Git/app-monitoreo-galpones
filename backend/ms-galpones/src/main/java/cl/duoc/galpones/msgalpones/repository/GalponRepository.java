package cl.duoc.galpones.msgalpones.repository;

import cl.duoc.galpones.msgalpones.model.Galpon;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla. JpaRepository ya trae guardar, buscar, listar y borrar. */
public interface GalponRepository extends JpaRepository<Galpon, Integer> {
}
