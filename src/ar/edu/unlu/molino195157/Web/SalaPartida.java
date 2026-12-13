package ar.edu.unlu.molino195157.Web;

import ar.edu.unlu.molino195157.Modelo.Clases.Juego;
import ar.edu.unlu.molino195157.Modelo.Enums.Eventos;
import ar.edu.unlu.molino195157.Web.dto.EstadoSalaDTO;
import ar.edu.unlu.molino195157.Web.dto.Requests.SesionSalaResponse;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import ar.edu.unlu.rmimvc.observer.IObservadorRemoto;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.rmi.RemoteException;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Representa una sala de partida aislada con su propio motor {@link Juego},
 * tokens de sesión para Blancas/Negras y suscriptores SSE en tiempo real.
 */
public class SalaPartida {
    private static final int MAX_HISTORIAL = 40;

    private final String codigo;
    private final String modo;
    private final Juego juego;
    private final String tokenBlancas;
    private String tokenNegras;
    private final String aliasBlancas;
    private String aliasNegras;
    private Instant ultimaActividad;
    private final List<String> historial = new ArrayList<>();
    private final CopyOnWriteArrayList<SseEmitter> emisores = new CopyOnWriteArrayList<>();

    public SalaPartida(String codigo, String aliasBlancas, String modo) {
        this.codigo = codigo;
        this.modo = normalizarModo(modo);
        this.aliasBlancas = aliasBlancas;
        this.tokenBlancas = UUID.randomUUID().toString();
        this.juego = Juego.crearPartidaAislada();
        this.ultimaActividad = Instant.now();

        try {
            this.juego.agregarObservador(new IObservadorRemoto() {
                @Override
                public void actualizar(IObservableRemoto observable, Object arg) throws RemoteException {
                    if (arg instanceof Eventos evento) {
                        registrarEventoJuego(evento);
                    }
                }
            });

            this.juego.registrarNuevoJugador(this.aliasBlancas, "__web__");

            switch (this.modo) {
                case "BOT_FACIL" -> {
                    if (!this.juego.jugarContraBot(this.aliasBlancas, "facil")) {
                        throw new IllegalStateException("No se pudo iniciar la sala contra Bot Fácil.");
                    }
                    this.aliasNegras = this.juego.consultarJugadorNegras();
                }
                case "BOT_INTERMEDIO" -> {
                    if (!this.juego.jugarContraBot(this.aliasBlancas, "intermedio")) {
                        throw new IllegalStateException("No se pudo iniciar la sala contra Bot Intermedio.");
                    }
                    this.aliasNegras = this.juego.consultarJugadorNegras();
                }
                case "PVP" -> {
                    if (!this.juego.jugadorBlancas(this.aliasBlancas)) {
                        throw new IllegalStateException("No se pudo asignar Blancas en la sala PvP.");
                    }
                    agregarLog("Sala PvP " + this.codigo + " creada por " + this.aliasBlancas + ". Esperando rival...");
                }
                default -> throw new IllegalArgumentException("Modo de juego no soportado: " + this.modo);
            }
        } catch (RemoteException e) {
            throw new IllegalStateException("Error inicializando el motor del juego.", e);
        }
    }

    private static String normalizarModo(String modo) {
        if (modo == null || modo.isBlank()) {
            return "BOT_INTERMEDIO";
        }
        String norm = modo.trim().toUpperCase(Locale.ROOT);
        return switch (norm) {
            case "BOT_FACIL", "FACIL" -> "BOT_FACIL";
            case "BOT_INTERMEDIO", "INTERMEDIO", "MEDIO" -> "BOT_INTERMEDIO";
            case "PVP", "MULTIJUGADOR" -> "PVP";
            default -> throw new IllegalArgumentException("Modo inválido. Usá BOT_FACIL, BOT_INTERMEDIO o PVP.");
        };
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTokenBlancas() {
        return tokenBlancas;
    }

    public Instant getUltimaActividad() {
        return ultimaActividad;
    }

    public synchronized SesionSalaResponse construirRespuestaCreador() {
        return new SesionSalaResponse(codigo, tokenBlancas, "BLANCAS", construirEstadoDTO());
    }

    public synchronized SesionSalaResponse unirseNegras(String aliasRival) {
        this.ultimaActividad = Instant.now();
        if (!"PVP".equals(this.modo)) {
            throw new IllegalArgumentException("Esta sala es contra la IA y no admite otro jugador.");
        }
        if (this.tokenNegras != null) {
            throw new IllegalArgumentException("La sala ya está completa.");
        }
        if (this.aliasBlancas.equalsIgnoreCase(aliasRival)) {
            throw new IllegalArgumentException("Elegí un alias distinto al de " + this.aliasBlancas + ".");
        }

        try {
            if (!this.juego.registrarNuevoJugador(aliasRival, "__web__")
                    || !this.juego.jugadorNegras(aliasRival)) {
                throw new IllegalStateException("No se pudo unir el segundo jugador a la sala.");
            }
            this.aliasNegras = aliasRival;
            this.tokenNegras = UUID.randomUUID().toString();
            EstadoSalaDTO dto = construirEstadoDTO();
            emitirEstado(dto);
            return new SesionSalaResponse(codigo, tokenNegras, "NEGRAS", dto);
        } catch (RemoteException e) {
            throw new IllegalStateException("Error al unir jugador.", e);
        }
    }

    public synchronized EstadoSalaDTO ingresarFicha(String token, String posicion) {
        this.ultimaActividad = Instant.now();
        String alias = resolverAliasPorToken(token);
        try {
            if (!this.juego.ingresarFicha(posicion, alias)) {
                throw new IllegalArgumentException("Jugada inválida al colocar ficha en " + posicion + ".");
            }
            EstadoSalaDTO dto = construirEstadoDTO();
            emitirEstado(dto);
            return dto;
        } catch (RemoteException e) {
            throw new IllegalStateException("Error procesando jugada.", e);
        }
    }

    public synchronized EstadoSalaDTO moverFicha(String token, String desde, String hasta) {
        this.ultimaActividad = Instant.now();
        String alias = resolverAliasPorToken(token);
        try {
            if (!this.juego.moverFicha(desde, hasta, alias)) {
                throw new IllegalArgumentException("Movimiento inválido de " + desde + " a " + hasta + ".");
            }
            EstadoSalaDTO dto = construirEstadoDTO();
            emitirEstado(dto);
            return dto;
        } catch (RemoteException e) {
            throw new IllegalStateException("Error procesando movimiento.", e);
        }
    }

    public synchronized EstadoSalaDTO eliminarFicha(String token, String posicion) {
        this.ultimaActividad = Instant.now();
        String alias = resolverAliasPorToken(token);
        try {
            if (!this.juego.eliminarFicha(posicion, alias)) {
                throw new IllegalArgumentException("No podés eliminar la ficha en " + posicion + " (verificá protección de molino).");
            }
            EstadoSalaDTO dto = construirEstadoDTO();
            emitirEstado(dto);
            return dto;
        } catch (RemoteException e) {
            throw new IllegalStateException("Error procesando eliminación.", e);
        }
    }

    public synchronized EstadoSalaDTO rendirse(String token) {
        this.ultimaActividad = Instant.now();
        String alias = resolverAliasPorToken(token);
        try {
            if (!this.juego.rendirse(alias)) {
                throw new IllegalArgumentException("No es posible rendirse en el estado actual.");
            }
            EstadoSalaDTO dto = construirEstadoDTO();
            emitirEstado(dto);
            return dto;
        } catch (RemoteException e) {
            throw new IllegalStateException("Error al procesar rendición.", e);
        }
    }

    public synchronized EstadoSalaDTO revancha(String token) {
        this.ultimaActividad = Instant.now();
        resolverAliasPorToken(token);
        if ("PVP".equals(this.modo) && (this.aliasNegras == null || this.tokenNegras == null)) {
            throw new IllegalArgumentException("Todavía falta que se una el oponente para iniciar revancha.");
        }
        try {
            this.juego.reiniciar();
            agregarLog("— Nueva partida (revancha) —");
            switch (this.modo) {
                case "BOT_FACIL" -> this.juego.jugarContraBot(this.aliasBlancas, "facil");
                case "BOT_INTERMEDIO" -> this.juego.jugarContraBot(this.aliasBlancas, "intermedio");
                case "PVP" -> {
                    this.juego.jugadorBlancas(this.aliasBlancas);
                    this.juego.jugadorNegras(this.aliasNegras);
                }
            }
            EstadoSalaDTO dto = construirEstadoDTO();
            emitirEstado(dto);
            return dto;
        } catch (RemoteException e) {
            throw new IllegalStateException("Error iniciando la revancha.", e);
        }
    }

    public synchronized List<String> consultarAdyacentesLibres(String posicion) {
        this.ultimaActividad = Instant.now();
        try {
            String[] adyacentes = this.juego.consultarAdyacentesLibres(posicion);
            return Arrays.asList(adyacentes);
        } catch (RemoteException e) {
            throw new IllegalStateException("Error consultando adyacentes.", e);
        }
    }

    public synchronized EstadoSalaDTO getEstadoActual() {
        this.ultimaActividad = Instant.now();
        return construirEstadoDTO();
    }

    public SseEmitter suscribir() {
        SseEmitter emitter = new SseEmitter(0L);
        this.emisores.add(emitter);
        emitter.onCompletion(() -> this.emisores.remove(emitter));
        emitter.onTimeout(() -> this.emisores.remove(emitter));
        emitter.onError(e -> this.emisores.remove(emitter));

        try {
            emitter.send(SseEmitter.event().name("estado").data(getEstadoActual()));
        } catch (Exception ex) {
            this.emisores.remove(emitter);
            emitter.complete();
        }
        return emitter;
    }

    private String resolverAliasPorToken(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token de jugador requerido.");
        }
        if (token.equals(this.tokenBlancas)) {
            return this.aliasBlancas;
        }
        if (this.tokenNegras != null && token.equals(this.tokenNegras)) {
            return this.aliasNegras;
        }
        throw new IllegalArgumentException("Token inválido para esta sala.");
    }

    private void registrarEventoJuego(Eventos evento) throws RemoteException {
        switch (evento) {
            case COMIENZO -> agregarLog("¡Comienza la partida!");
            case INGRESOFICHA -> agregarLog(juego.consultarUltimoJugador() + " colocó ficha en " + juego.consultarUltimaCasilla() + ".");
            case MOLINO -> agregarLog("¡Molino formado! Puede eliminar una ficha rival.");
            case FICHAELIMINADA -> agregarLog(juego.consultarUltimoJugador() + " eliminó ficha en " + juego.consultarUltimaCasilla() + ".");
            case SEGUNDAFASE -> agregarLog("¡Comienza la segunda fase! Ahora mové hacia casillas adyacentes.");
            case MUEVEFICHA -> {
                String[] mov = juego.consultarUltimoMovimiento();
                if (mov != null && mov.length == 2) {
                    agregarLog(juego.consultarUltimoJugador() + " movió de " + mov[0] + " a " + mov[1] + ".");
                }
            }
            case GANADOR -> agregarLog("¡Partida finalizada! Ganador: " + juego.consultarGanador() + ".");
            case CAMBIOTURNO -> {
                // El turno ya se refleja explícitamente en EstadoSalaDTO.turno
            }
        }
    }

    private void agregarLog(String mensaje) {
        this.historial.add(mensaje);
        while (this.historial.size() > MAX_HISTORIAL) {
            this.historial.remove(0);
        }
    }

    private EstadoSalaDTO construirEstadoDTO() {
        try {
            String blancas = this.juego.consultarJugadorBlancas();
            String negras = this.juego.consultarJugadorNegras();
            boolean esperando = blancas == null || negras == null;

            Map<String, String> mapaTablero = new LinkedHashMap<>();
            if (blancas != null) {
                for (String pos : this.juego.posicionesJugador(blancas)) {
                    mapaTablero.put(pos, "BLANCAS");
                }
            }
            if (negras != null) {
                for (String pos : this.juego.posicionesJugador(negras)) {
                    mapaTablero.put(pos, "NEGRAS");
                }
            }

            List<String> enMolino = Arrays.asList(this.juego.consultarPosicionesEnMolino());

            return new EstadoSalaDTO(
                    this.codigo,
                    this.modo,
                    esperando,
                    this.juego.consultarFase().name(),
                    this.juego.consultarModoEliminar(),
                    this.juego.getTurnoDeJugador(),
                    blancas,
                    negras,
                    blancas != null ? this.juego.consultarFichasPorColocar(blancas) : 9,
                    negras != null ? this.juego.consultarFichasPorColocar(negras) : 9,
                    blancas != null ? this.juego.consultarFichasEliminadas(blancas) : 0,
                    negras != null ? this.juego.consultarFichasEliminadas(negras) : 0,
                    this.juego.consultarGanador(),
                    Collections.unmodifiableMap(mapaTablero),
                    Collections.unmodifiableList(enMolino),
                    List.copyOf(this.historial)
            );
        } catch (RemoteException e) {
            throw new IllegalStateException("No se pudo serializar el estado de la sala.", e);
        }
    }

    private void emitirEstado(EstadoSalaDTO dto) {
        for (SseEmitter emitter : this.emisores) {
            try {
                emitter.send(SseEmitter.event().name("estado").data(dto));
            } catch (Exception ex) {
                this.emisores.remove(emitter);
                emitter.complete();
            }
        }
    }
}
