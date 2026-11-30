package cl.duoc.galpones.msgalpones.controller;

import cl.duoc.galpones.msgalpones.dto.ObservacionRequest;
import cl.duoc.galpones.msgalpones.model.Observacion;
import cl.duoc.galpones.msgalpones.service.ObservacionService;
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

/** Endpoints CRUD de observaciones: listar, crear, editar y eliminar. */
@RestController
@RequestMapping("/api/observaciones")
public class ObservacionController {

    private final ObservacionService service;

    public ObservacionController(ObservacionService service) {
        this.service = service;
    }

    @GetMapping
    public List<Observacion> listar() {
        return service.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Observacion crear(@Valid @RequestBody ObservacionRequest datos) {
        return service.crear(datos);
    }

    @PutMapping("/{id}")
    public Observacion actualizar(@PathVariable("id") Long id,
                                  @Valid @RequestBody ObservacionRequest datos) {
        return service.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable("id") Long id) {
        service.eliminar(id);
    }
}
