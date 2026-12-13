package ar.edu.unlu.molino195157.Web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada web (API REST + Server-Sent Events) para jugar El Molino
 * desde navegador manteniendo intactas las reglas del modelo original.
 */
@SpringBootApplication
public class MolinoWebApplication {
    public static void main(String[] args) {
        SpringApplication.run(MolinoWebApplication.class, args);
    }
}
