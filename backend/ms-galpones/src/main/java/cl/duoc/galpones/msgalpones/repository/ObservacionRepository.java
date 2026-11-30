package cl.duoc.galpones.msgalpones.repository;

import cl.duoc.galpones.msgalpones.model.Observacion;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla. JpaRepository ya trae guardar, buscar, listar y borrar. */
public interface ObservacionRepository extends JpaRepository<Observacion, Long> {
}
