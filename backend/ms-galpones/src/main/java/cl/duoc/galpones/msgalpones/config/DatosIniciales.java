package cl.duoc.galpones.msgalpones.config;

import cl.duoc.galpones.msgalpones.model.Galpon;
import cl.duoc.galpones.msgalpones.model.Medicion;
import cl.duoc.galpones.msgalpones.repository.GalponRepository;
import cl.duoc.galpones.msgalpones.repository.MedicionRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Al arrancar, carga datos de ejemplo solo si la base de datos está vacía. */
@Component
public class DatosIniciales implements CommandLineRunner {

    private static final long TREINTA_MINUTOS = 30 * 60_000L;

    private final GalponRepository galponRepository;
    private final MedicionRepository medicionRepository;

    public DatosIniciales(GalponRepository galponRepository, MedicionRepository medicionRepository) {
        this.galponRepository = galponRepository;
        this.medicionRepository = medicionRepository;
    }

    @Override
    public void run(String... args) {
        if (galponRepository.count() > 0) {
            return;
        }
        galponRepository.saveAll(List.of(
                new Galpon(1, "Granja Norte", "Galpón 1", 20, 35, 50, 80),
                new Galpon(2, "Granja Norte", "Galpón 2", 20, 35, 45, 75),
                new Galpon(3, "Granja Sur", "Galpón 3", 14, 30, 40, 70),
                new Galpon(4, "Granja Sur", "Galpón 4", 13, 28, 40, 75)
        ));

        // Cada par es {temperatura, humedad}. El primero de cada fila es el más reciente.
        guardarSerie(1, new double[][]{{38.2, 85}, {36.5, 82}, {33.0, 78}, {31.2, 72}, {29.8, 68}, {28.5, 65}});
        guardarSerie(2, new double[][]{{33.4, 74}, {32.9, 72}, {31.0, 70}, {29.5, 66}, {28.0, 63}, {27.2, 60}});
        guardarSerie(3, new double[][]{{9.5, 48}, {11.8, 50}, {15.2, 55}, {17.0, 57}, {19.5, 60}, {20.8, 62}});
        guardarSerie(4, new double[][]{{21.0, 58}, {20.5, 57}, {20.0, 59}, {19.8, 60}, {20.2, 58}, {21.5, 56}});
    }

    private void guardarSerie(int galponId, double[][] valores) {
        long ahora = System.currentTimeMillis();
        for (int i = 0; i < valores.length; i++) {
            medicionRepository.save(new Medicion(
                    galponId, valores[i][0], valores[i][1], ahora - i * TREINTA_MINUTOS));
        }
    }
}
