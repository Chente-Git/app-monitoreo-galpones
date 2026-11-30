package cl.duoc.galpones.msgalpones.service;

import cl.duoc.galpones.msgalpones.dto.MedicionRequest;
import cl.duoc.galpones.msgalpones.dto.UmbralesRequest;
import cl.duoc.galpones.msgalpones.model.Galpon;
import cl.duoc.galpones.msgalpones.model.Medicion;
import cl.duoc.galpones.msgalpones.repository.GalponRepository;
import cl.duoc.galpones.msgalpones.repository.MedicionRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Reglas de galpones y mediciones. */
@Service
public class GalponService {

    private final GalponRepository galponRepository;
    private final MedicionRepository medicionRepository;

    public GalponService(GalponRepository galponRepository, MedicionRepository medicionRepository) {
        this.galponRepository = galponRepository;
        this.medicionRepository = medicionRepository;
    }

    public List<Galpon> listarGalpones() {
        return galponRepository.findAll();
    }

    public Galpon actualizarUmbrales(Integer id, UmbralesRequest datos) {
        if (datos.tempMin() >= datos.tempMax() || datos.humMin() >= datos.humMax()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El máximo debe ser mayor que el mínimo");
        }
        Galpon galpon = buscarGalpon(id);
        galpon.cambiarUmbrales(datos.tempMin(), datos.tempMax(), datos.humMin(), datos.humMax());
        return galponRepository.save(galpon);
    }

    public List<Medicion> listarMediciones() {
        return medicionRepository.findAll();
    }

    public Medicion registrarMedicion(MedicionRequest datos) {
        buscarGalpon(datos.galponId()); // responde 404 si el galpón no existe
        Medicion medicion = new Medicion(
                datos.galponId(), datos.temperatura(), datos.humedad(), System.currentTimeMillis());
        return medicionRepository.save(medicion);
    }

    private Galpon buscarGalpon(Integer id) {
        return galponRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Galpón no encontrado"));
    }
}
