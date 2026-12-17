package cl.duoc.galpones.msalertas.repository;

import cl.duoc.galpones.msalertas.model.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla de usuarios. JpaRepository ya trae save, findAll, findById y deleteById. */
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    /** Spring arma la consulta a partir del nombre del método. */
    Optional<Usuario> findByCorreoIgnoreCase(String correo);
}
