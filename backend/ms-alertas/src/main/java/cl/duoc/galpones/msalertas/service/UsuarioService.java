package cl.duoc.galpones.msalertas.service;

import cl.duoc.galpones.msalertas.dto.LoginRequest;
import cl.duoc.galpones.msalertas.dto.PerfilRequest;
import cl.duoc.galpones.msalertas.dto.RecuperarResponse;
import cl.duoc.galpones.msalertas.dto.RegistroRequest;
import cl.duoc.galpones.msalertas.dto.UsuarioResponse;
import cl.duoc.galpones.msalertas.model.Rol;
import cl.duoc.galpones.msalertas.model.Usuario;
import cl.duoc.galpones.msalertas.repository.UsuarioRepository;
import java.util.List;
import java.util.Random;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Reglas de los usuarios: login, registro, recuperar clave, perfil y administración. */
@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final Random random = new Random();

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    /** Deben coincidir correo y clave. Si no, responde 401. */
    public UsuarioResponse iniciarSesion(LoginRequest datos) {
        Usuario usuario = repository.findByCorreoIgnoreCase(datos.correo().trim())
                .filter(u -> u.getClave().equals(datos.clave()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Credenciales incorrectas"));
        return aRespuesta(usuario);
    }

    /** Toda cuenta nueva parte como OPERARIO; solo el administrador puede subirle el rol. */
    public UsuarioResponse registrar(RegistroRequest datos) {
        String correo = datos.correo().trim();
        if (repository.findByCorreoIgnoreCase(correo).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }
        Usuario nuevo = new Usuario(datos.nombre().trim(), correo, datos.clave(), Rol.OPERARIO);
        return aRespuesta(repository.save(nuevo));
    }

    /**
     * Crea una clave temporal y la devuelve. En una app real se enviaría por correo;
     * aquí la respuesta simula ese correo.
     */
    public RecuperarResponse recuperarClave(String correo) {
        Usuario usuario = repository.findByCorreoIgnoreCase(correo.trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe una cuenta con ese correo"));
        String claveTemporal = "Galpon" + (1000 + random.nextInt(9000));
        usuario.setClave(claveTemporal);
        repository.save(usuario);
        return new RecuperarResponse("Te enviamos una clave temporal", claveTemporal);
    }

    /** Cambia nombre y correo. La clave solo cambia si viene escrita. */
    public UsuarioResponse actualizarPerfil(Integer id, PerfilRequest datos) {
        Usuario usuario = buscar(id);
        String correo = datos.correo().trim();
        boolean correoDeOtro = repository.findByCorreoIgnoreCase(correo)
                .filter(otro -> !otro.getId().equals(id))
                .isPresent();
        if (correoDeOtro) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }
        usuario.setNombre(datos.nombre().trim());
        usuario.setCorreo(correo);
        if (datos.claveNueva() != null && !datos.claveNueva().isBlank()) {
            if (datos.claveNueva().length() < 8) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Clave muy corta");
            }
            usuario.setClave(datos.claveNueva());
        }
        return aRespuesta(repository.save(usuario));
    }

    public List<UsuarioResponse> listar() {
        return repository.findAll().stream().map(this::aRespuesta).toList();
    }

    public UsuarioResponse cambiarRol(Integer id, Rol rol) {
        Usuario usuario = buscar(id);
        usuario.setRol(rol);
        return aRespuesta(repository.save(usuario));
    }

    public void eliminar(Integer id) {
        repository.delete(buscar(id));
    }

    private Usuario buscar(Integer id) {
        return repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    /** Nunca se devuelve la clave a la app. */
    private UsuarioResponse aRespuesta(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getCorreo(), u.getRol());
    }
}
