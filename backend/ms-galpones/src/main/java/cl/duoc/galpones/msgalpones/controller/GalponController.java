package cl.duoc.galpones.msgalpones.controller;

import cl.duoc.galpones.msgalpones.dto.MedicionRequest;
import cl.duoc.galpones.msgalpones.dto.UmbralesRequest;
import cl.duoc.galpones.msgalpones.model.Galpon;
import cl.duoc.galpones.msgalpones.model.Medicion;
import cl.duoc.galpones.msgalpones.service.GalponService;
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

/** Endpoints de galpones y mediciones. */
@RestController
@RequestMapping("/api")
public class GalponController {

    private final GalponService service;

    public GalponController(GalponService service) {
        this.service = service;
    }

    @GetMapping("/galpones")
    public List<Galpon> listarGalpones() {
        return service.listarGalpones();
    }

    @PutMapping("/galpones/{id}/umbrales")
    public Galpon actualizarUmbrales(@PathVariable("id") Integer id,
                                     @Valid @RequestBody UmbralesRequest datos) {
        return service.actualizarUmbrales(id, datos);
    }

    @GetMapping("/mediciones")
    public List<Medicion> listarMediciones() {
        return service.listarMediciones();
    }

    @PostMapping("/mediciones")
    @ResponseStatus(HttpStatus.CREATED)
    public Medicion registrarMedicion(@Valid @RequestBody MedicionRequest datos) {
        return service.registrarMedicion(datos);
    }
}
