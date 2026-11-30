package cl.duoc.galpones.msalertas.controller;

import cl.duoc.galpones.msalertas.dto.AccionRequest;
import cl.duoc.galpones.msalertas.dto.EstadoRequest;
import cl.duoc.galpones.msalertas.model.Accion;
import cl.duoc.galpones.msalertas.model.Alerta;
import cl.duoc.galpones.msalertas.service.AlertaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de alertas y acciones. */
@RestController
@RequestMapping("/api")
public class AlertaController {

    private final AlertaService service;

    public AlertaController(AlertaService service) {
        this.service = service;
    }

    @GetMapping("/alertas")
    public List<Alerta> listarAlertas() {
        return service.listarAlertas();
    }

    @PutMapping("/alertas/{id}/estado")
    public Alerta cambiarEstado(@PathVariable("id") Long id,
                                @Valid @RequestBody EstadoRequest datos) {
        return service.cambiarEstado(id, datos.estado());
    }

    @GetMapping("/acciones")
    public List<Accion> listarAcciones() {
        return service.listarAcciones();
    }

    @PostMapping("/acciones")
    @ResponseStatus(HttpStatus.CREATED)
    public Accion registrarAccion(@Valid @RequestBody AccionRequest datos) {
        return service.registrarAccion(datos);
    }
}
