package cl.duoc.galpones.msgalpones.service;

import cl.duoc.galpones.msgalpones.dto.ObservacionRequest;
import cl.duoc.galpones.msgalpones.model.Observacion;
import cl.duoc.galpones.msgalpones.repository.ObservacionRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** CRUD de observaciones. */
@Service
public class ObservacionService {

    private final ObservacionRepository repository;

    public ObservacionService(ObservacionRepository repository) {
        this.repository = repository;
    }

    public List<Observacion> listar() {
        return repository.findAll();
    }

    public Observacion crear(ObservacionRequest datos) {
        Observacion observacion = new Observacion(
                datos.galponId(), datos.descripcion().trim(), datos.fechaHora());
        return repository.save(observacion);
    }

    public Observacion actualizar(Long id, ObservacionRequest datos) {
        Observacion observacion = buscar(id);
        observacion.editar(datos.galponId(), datos.descripcion().trim());
        return repository.save(observacion);
    }

    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private Observacion buscar(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Observación no encontrada"));
    }
}
