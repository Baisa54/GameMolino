package ar.edu.unlu.molino195157.Web;

import ar.edu.unlu.molino195157.Web.dto.EstadoSalaDTO;
import ar.edu.unlu.molino195157.Web.dto.Requests.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Controlador REST + SSE para partidas web de GameMolino.
 */
@RestController
@RequestMapping("/api")
public class MolinoRestController {

    private final GestorSalasWeb gestor;

    public MolinoRestController(GestorSalasWeb gestor) {
        this.gestor = gestor;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "ok",
                "service", "GameMolino API",
                "version", "2.1.0"
        );
    }

    @PostMapping("/salas")
    public ResponseEntity<SesionSalaResponse> crearSala(@RequestBody CrearSalaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(gestor.crearSala(request.alias(), request.modo()));
    }

    @PostMapping("/salas/{codigo}/unirse")
    public SesionSalaResponse unirseSala(
            @PathVariable String codigo,
            @RequestBody UnirseSalaRequest request) {
        return gestor.unirseSala(codigo, request.alias());
    }

    @GetMapping("/salas/{codigo}")
    public EstadoSalaDTO obtenerEstado(@PathVariable String codigo) {
        return gestor.obtenerEstado(codigo);
    }

    @GetMapping("/salas/{codigo}/adyacentes/{posicion}")
    public List<String> consultarAdyacentes(
            @PathVariable String codigo,
            @PathVariable String posicion) {
        return gestor.consultarAdyacentesLibres(codigo, posicion);
    }

    @PostMapping("/salas/{codigo}/ingresar")
    public EstadoSalaDTO ingresarFicha(
            @PathVariable String codigo,
            @RequestBody PosicionRequest request) {
        return gestor.ingresarFicha(codigo, request.token(), request.posicion());
    }

    @PostMapping("/salas/{codigo}/mover")
    public EstadoSalaDTO moverFicha(
            @PathVariable String codigo,
            @RequestBody MoverRequest request) {
        return gestor.moverFicha(codigo, request.token(), request.desde(), request.hasta());
    }

    @PostMapping("/salas/{codigo}/eliminar")
    public EstadoSalaDTO eliminarFicha(
            @PathVariable String codigo,
            @RequestBody PosicionRequest request) {
        return gestor.eliminarFicha(codigo, request.token(), request.posicion());
    }

    @PostMapping("/salas/{codigo}/rendirse")
    public EstadoSalaDTO rendirse(
            @PathVariable String codigo,
            @RequestBody TokenRequest request) {
        return gestor.rendirse(codigo, request.token());
    }

    @PostMapping("/salas/{codigo}/revancha")
    public EstadoSalaDTO revancha(
            @PathVariable String codigo,
            @RequestBody TokenRequest request) {
        return gestor.revancha(codigo, request.token());
    }

    @GetMapping(value = "/salas/{codigo}/eventos", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter suscribirEventos(@PathVariable String codigo) {
        return gestor.suscribirEventos(codigo);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }
}
