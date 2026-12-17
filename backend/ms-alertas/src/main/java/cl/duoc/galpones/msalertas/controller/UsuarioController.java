package cl.duoc.galpones.msalertas.controller;

import cl.duoc.galpones.msalertas.dto.LoginRequest;
import cl.duoc.galpones.msalertas.dto.PerfilRequest;
import cl.duoc.galpones.msalertas.dto.RecuperarRequest;
import cl.duoc.galpones.msalertas.dto.RecuperarResponse;
import cl.duoc.galpones.msalertas.dto.RegistroRequest;
import cl.duoc.galpones.msalertas.dto.RolRequest;
import cl.duoc.galpones.msalertas.dto.UsuarioResponse;
import cl.duoc.galpones.msalertas.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de usuarios: CRUD completo más login y recuperación de clave. */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public UsuarioResponse iniciarSesion(@Valid @RequestBody LoginRequest datos) {
        return service.iniciarSesion(datos);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest datos) {
        return service.registrar(datos);
    }

    @PostMapping("/recuperar-clave")
    public RecuperarResponse recuperarClave(@Valid @RequestBody RecuperarRequest datos) {
        return service.recuperarClave(datos.correo());
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return service.listar();
    }

    @PutMapping("/{id}")
    public UsuarioResponse actualizarPerfil(@PathVariable("id") Integer id,
                                            @Valid @RequestBody PerfilRequest datos) {
        return service.actualizarPerfil(id, datos);
    }

    @PutMapping("/{id}/rol")
    public UsuarioResponse cambiarRol(@PathVariable("id") Integer id,
                                      @Valid @RequestBody RolRequest datos) {
        return service.cambiarRol(id, datos.rol());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable("id") Integer id) {
        service.eliminar(id);
    }
}
