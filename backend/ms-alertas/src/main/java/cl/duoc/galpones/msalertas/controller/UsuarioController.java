package cl.duoc.galpones.msalertas.controller;

import cl.duoc.galpones.msalertas.dto.LoginRequest;
import cl.duoc.galpones.msalertas.dto.UsuarioResponse;
import cl.duoc.galpones.msalertas.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint de inicio de sesión. */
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
}
