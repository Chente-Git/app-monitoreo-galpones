package cl.duoc.galpones.msalertas.repository;

import cl.duoc.galpones.msalertas.model.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla. JpaRepository ya trae guardar, buscar, listar y borrar. */
public interface AlertaRepository extends JpaRepository<Alerta, Long> {
}
