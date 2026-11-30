package cl.duoc.galpones.msalertas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Punto de entrada del microservicio de alertas, acciones y usuarios. */
@SpringBootApplication
public class MsAlertasApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsAlertasApplication.class, args);
    }
}
