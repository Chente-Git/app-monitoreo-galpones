package cl.duoc.galpones.msalertas.service;

import cl.duoc.galpones.msalertas.dto.LoginRequest;
import cl.duoc.galpones.msalertas.dto.UsuarioResponse;
import cl.duoc.galpones.msalertas.model.Usuario;
import cl.duoc.galpones.msalertas.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Inicio de sesión. */
@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    /** Deben coincidir correo, clave y perfil. Si no, responde 401. */
    public UsuarioResponse iniciarSesion(LoginRequest datos) {
        Usuario usuario = repository.findByCorreoIgnoreCase(datos.correo().trim())
                .filter(u -> u.getClave().equals(datos.clave()) && u.getRol() == datos.rol())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Credenciales incorrectas"));
        return new UsuarioResponse(
                usuario.getId(), usuario.getNombre(), usuario.getCorreo(), usuario.getRol());
    }
}
