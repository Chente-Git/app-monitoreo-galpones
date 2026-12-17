package cl.duoc.galpones.msalertas.config;

import cl.duoc.galpones.msalertas.model.Alerta;
import cl.duoc.galpones.msalertas.model.EstadoAlerta;
import cl.duoc.galpones.msalertas.model.EstadoGalpon;
import cl.duoc.galpones.msalertas.model.Rol;
import cl.duoc.galpones.msalertas.model.Usuario;
import cl.duoc.galpones.msalertas.repository.AlertaRepository;
import cl.duoc.galpones.msalertas.repository.UsuarioRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Al arrancar, carga usuarios y alertas de ejemplo solo si las tablas están vacías. */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final AlertaRepository alertaRepository;

    public DatosIniciales(UsuarioRepository usuarioRepository, AlertaRepository alertaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.alertaRepository = alertaRepository;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            usuarioRepository.saveAll(List.of(
                    new Usuario("Carlos Rojas", "operario@galpones.cl", "Operario123", Rol.OPERARIO),
                    new Usuario("María Soto", "supervisor@galpones.cl", "Supervisor123", Rol.SUPERVISOR),
                    new Usuario("Andrés Vidal", "jefatura@galpones.cl", "Jefatura123", Rol.JEFATURA),
                    new Usuario("Paula Díaz", "admin@galpones.cl", "Admin1234", Rol.ADMINISTRADOR)
            ));
        }
        if (alertaRepository.count() == 0) {
            long ahora = System.currentTimeMillis();
            long minuto = 60_000L;
            long hora = 60 * minuto;
            alertaRepository.saveAll(List.of(
                    new Alerta(1, EstadoGalpon.CRITICO, 38.2, 85, ahora - 10 * minuto, EstadoAlerta.PENDIENTE),
                    new Alerta(3, EstadoGalpon.CRITICO, 9.5, 48, ahora - 45 * minuto, EstadoAlerta.EN_ATENCION),
                    new Alerta(2, EstadoGalpon.ADVERTENCIA, 33.4, 74, ahora - 2 * hora, EstadoAlerta.PENDIENTE),
                    new Alerta(4, EstadoGalpon.ADVERTENCIA, 14.0, 62, ahora - 3 * hora, EstadoAlerta.PENDIENTE),
                    new Alerta(1, EstadoGalpon.ADVERTENCIA, 32.8, 78, ahora - 5 * hora, EstadoAlerta.RESUELTA),
                    new Alerta(2, EstadoGalpon.CRITICO, 37.1, 90, ahora - 8 * hora, EstadoAlerta.PENDIENTE),
                    new Alerta(3, EstadoGalpon.ADVERTENCIA, 15.2, 55, ahora - 26 * hora, EstadoAlerta.RESUELTA)
            ));
        }
    }
}
