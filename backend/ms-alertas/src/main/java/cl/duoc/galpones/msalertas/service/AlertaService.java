package cl.duoc.galpones.msalertas.service;

import cl.duoc.galpones.msalertas.dto.AccionRequest;
import cl.duoc.galpones.msalertas.model.Accion;
import cl.duoc.galpones.msalertas.model.Alerta;
import cl.duoc.galpones.msalertas.model.EstadoAlerta;
import cl.duoc.galpones.msalertas.repository.AccionRepository;
import cl.duoc.galpones.msalertas.repository.AlertaRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Reglas de alertas y acciones. */
@Service
public class AlertaService {

    private final AlertaRepository alertaRepository;
    private final AccionRepository accionRepository;

    public AlertaService(AlertaRepository alertaRepository, AccionRepository accionRepository) {
        this.alertaRepository = alertaRepository;
        this.accionRepository = accionRepository;
    }

    public List<Alerta> listarAlertas() {
        return alertaRepository.findAll();
    }

    public Alerta cambiarEstado(Long id, EstadoAlerta estado) {
        Alerta alerta = buscarAlerta(id);
        alerta.cambiarEstado(estado);
        return alertaRepository.save(alerta);
    }

    public List<Accion> listarAcciones() {
        return accionRepository.findAll();
    }

    public Accion registrarAccion(AccionRequest datos) {
        buscarAlerta(datos.alertaId()); // responde 404 si la alerta no existe
        Accion accion = new Accion(datos.alertaId(), datos.usuarioId(), datos.tipo(),
                datos.descripcion().trim(), datos.fechaHora());
        return accionRepository.save(accion);
    }

    private Alerta buscarAlerta(Long id) {
        return alertaRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alerta no encontrada"));
    }
}
