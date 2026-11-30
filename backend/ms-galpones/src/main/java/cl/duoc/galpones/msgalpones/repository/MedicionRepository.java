package cl.duoc.galpones.msgalpones.repository;

import cl.duoc.galpones.msgalpones.model.Medicion;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla. JpaRepository ya trae guardar, buscar, listar y borrar. */
public interface MedicionRepository extends JpaRepository<Medicion, Long> {
}
