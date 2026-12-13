package ar.edu.unlu.molino195157.Web;

import ar.edu.unlu.molino195157.Web.dto.EstadoSalaDTO;
import ar.edu.unlu.molino195157.Web.dto.Requests.SesionSalaResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Administra las salas activas en memoria para partidas web concurrentes.
 */
@Service
public class GestorSalasWeb {
    private static final String ALFABETO_CODIGO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final Duration EXPIRACION_SALA = Duration.ofHours(2);

    private final Map<String, SalaPartida> salas = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public SesionSalaResponse crearSala(String alias, String modo) {
        limpiarSalasInactivas();
        String aliasLimpio = validarAlias(alias);
        String codigo = generarCodigoUnico();
        SalaPartida sala = new SalaPartida(codigo, aliasLimpio, modo);
        salas.put(codigo, sala);
        return sala.construirRespuestaCreador();
    }

    public SesionSalaResponse unirseSala(String codigo, String alias) {
        SalaPartida sala = obtenerSala(codigo);
        return sala.unirseNegras(validarAlias(alias));
    }

    public EstadoSalaDTO obtenerEstado(String codigo) {
        return obtenerSala(codigo).getEstadoActual();
    }

    public List<String> consultarAdyacentesLibres(String codigo, String posicion) {
        return obtenerSala(codigo).consultarAdyacentesLibres(posicion);
    }

    public EstadoSalaDTO ingresarFicha(String codigo, String token, String posicion) {
        if (posicion == null || posicion.isBlank()) {
            throw new IllegalArgumentException("Indicá una casilla válida.");
        }
        return obtenerSala(codigo).ingresarFicha(token, posicion.trim().toUpperCase(Locale.ROOT));
    }

    public EstadoSalaDTO moverFicha(String codigo, String token, String desde, String hasta) {
        if (desde == null || desde.isBlank() || hasta == null || hasta.isBlank()) {
            throw new IllegalArgumentException("Indicá origen y destino válidos.");
        }
        return obtenerSala(codigo).moverFicha(
                token,
                desde.trim().toUpperCase(Locale.ROOT),
                hasta.trim().toUpperCase(Locale.ROOT));
    }

    public EstadoSalaDTO eliminarFicha(String codigo, String token, String posicion) {
        if (posicion == null || posicion.isBlank()) {
            throw new IllegalArgumentException("Indicá una casilla válida para eliminar.");
        }
        return obtenerSala(codigo).eliminarFicha(token, posicion.trim().toUpperCase(Locale.ROOT));
    }

    public EstadoSalaDTO rendirse(String codigo, String token) {
        return obtenerSala(codigo).rendirse(token);
    }

    public EstadoSalaDTO revancha(String codigo, String token) {
        return obtenerSala(codigo).revancha(token);
    }

    public SseEmitter suscribirEventos(String codigo) {
        return obtenerSala(codigo).suscribir();
    }

    private SalaPartida obtenerSala(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new NoSuchElementException("Código de sala inválido.");
        }
        SalaPartida sala = salas.get(codigo.trim().toUpperCase(Locale.ROOT));
        if (sala == null) {
            throw new NoSuchElementException("No existe ninguna sala activa con el código " + codigo + ".");
        }
        return sala;
    }

    private String validarAlias(String alias) {
        if (alias == null || alias.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingresá un alias para jugar.");
        }
        String limpio = alias.trim();
        if (limpio.length() > 24) {
            return limpio.substring(0, 24);
        }
        return limpio;
    }

    private String generarCodigoUnico() {
        String codigo;
        do {
            StringBuilder sb = new StringBuilder(6);
            for (int i = 0; i < 6; i++) {
                sb.append(ALFABETO_CODIGO.charAt(random.nextInt(ALFABETO_CODIGO.length())));
            }
            codigo = sb.toString();
        } while (salas.containsKey(codigo));
        return codigo;
    }

    private void limpiarSalasInactivas() {
        Instant limite = Instant.now().minus(EXPIRACION_SALA);
        salas.entrySet().removeIf(entry -> entry.getValue().getUltimaActividad().isBefore(limite));
    }
}
