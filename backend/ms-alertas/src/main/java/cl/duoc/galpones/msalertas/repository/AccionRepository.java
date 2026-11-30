package cl.duoc.galpones.msalertas.repository;

import cl.duoc.galpones.msalertas.model.Accion;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla. JpaRepository ya trae guardar, buscar, listar y borrar. */
public interface AccionRepository extends JpaRepository<Accion, Long> {
}
