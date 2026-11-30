package cl.duoc.galpones.msgalpones;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Punto de entrada del microservicio de galpones, mediciones y observaciones. */
@SpringBootApplication
public class MsGalponesApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsGalponesApplication.class, args);
    }
}
