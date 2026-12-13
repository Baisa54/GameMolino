package ar.edu.unlu.molino195157.Web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;

/**
 * Configura CORS leyendo la variable de entorno ALLOWED_ORIGINS
 * (ej. URL de Vercel o GitHub Pages) para el despliegue desacoplado.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String rawOrigins = System.getenv("ALLOWED_ORIGINS");
        String[] patterns;
        if (rawOrigins == null || rawOrigins.isBlank()) {
            patterns = new String[]{"*"};
        } else {
            patterns = Arrays.stream(rawOrigins.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toArray(String[]::new);
            if (patterns.length == 0) {
                patterns = new String[]{"*"};
            }
        }

        registry.addMapping("/api/**")
                .allowedOriginPatterns(patterns)
                .allowedMethods("GET", "POST", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }
}
