package ar.edu.unlu.molino195157.Modelo.Clases;
import ar.edu.unlu.molino195157.Modelo.Bot.BotFacil;
import ar.edu.unlu.molino195157.Modelo.Bot.BotIntermedio;
import ar.edu.unlu.molino195157.Modelo.Bot.DificultadBot;
import ar.edu.unlu.molino195157.Modelo.Bot.EstrategiaBot;
import ar.edu.unlu.molino195157.Modelo.Bot.MovimientoBot;
import ar.edu.unlu.molino195157.Modelo.Enums.Eventos;
import ar.edu.unlu.molino195157.Modelo.Enums.Fase;
import ar.edu.unlu.molino195157.Modelo.Enums.Posicion;
import ar.edu.unlu.molino195157.Modelo.Estados.*;
import ar.edu.unlu.molino195157.Modelo.Interfaces.IJuego;
import ar.edu.unlu.molino195157.Modelo.Persistencia.AdministradorPartidasGuardadas;
import ar.edu.unlu.molino195157.Modelo.Validaciones.*;
import ar.edu.unlu.rmimvc.observer.ObservableRemoto;

import java.awt.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

public class Juego extends ObservableRemoto implements IJuego, Serializable {
    private static final long serialVersionUID = 1L;

    public static final String ALIAS_BOT_FACIL = "Bot (Fácil)";
    public static final String ALIAS_BOT_INTERMEDIO = "Bot (Intermedio)";

    //-------------------------------------------------------------------------------------
    // Atributos
    //-------------------------------------------------------------------------------------
    private static Juego instancia;
    private final AdministradorPartidasGuardadas administradorGuardados;

    //atributos administrativos
    private List<Jugador> jugadores;

    //Atributos Clase Juego
    private Jugador jugador1;
    private Jugador jugador2;
    private Tablero tablero;
    private EstadoJuego estadoActual;
    private String aliasGanador;

    //Atributos Propios
    private int fichasColocadasJugador1;
    private int fichasColocadasJugador2;
    private String turnoDeJugador;
    private int fichasEliminadasJugador1;
    private int fichasEliminadasJugador2;

    //Atributos para control de juego
    private String[] ultimoMovimientoPosiciones;
    private String ultimoJugador;
    private String ultimaCasilla;

    // Estrategia Bot (patron Strategy)
    private EstrategiaBot estrategiaBot;
    private String aliasBot;
    private transient boolean botEjecutando = false;

    // Cadenas de validacion (transient por serializacion)
    private transient ValidadorJugada cadenaIngresar;
    private transient ValidadorJugada cadenaMover;
    private transient ValidadorJugada cadenaEliminar;

    //-------------------------------------------------------------------------------------
    // Constructor
    //-------------------------------------------------------------------------------------

    private Juego() {
        this.estadoActual = new EstadoSinComenzar();
        this.tablero = new Tablero();
        this.fichasEliminadasJugador1 = 0;
        this.fichasEliminadasJugador2 = 0;
        this.jugadores = new ArrayList<>();
        this.fichasColocadasJugador1 = 0;
        this.fichasColocadasJugador2 = 0;
        this.administradorGuardados = new AdministradorPartidasGuardadas();
    }

    //-------------------------------------------------------------------------------------
    // Metodo Singleton
    //-------------------------------------------------------------------------------------
    public static synchronized Juego getInstancia() {
        if (instancia == null) {
            instancia = new Juego();
        }
        return instancia;
    }

    /**
     * Crea una instancia aislada del motor de reglas para sesiones web concurrentes
     * sin alterar el Singleton utilizado por el servidor RMI clásico.
     */
    public static Juego crearPartidaAislada() {
        return new Juego();
    }

    //-------------------------------------------------------------------------------------
    // instancia para serializar
    //-------------------------------------------------------------------------------------

    public static synchronized void setInstancia(Juego nuevaInstancia) {
        if (nuevaInstancia != null) {
            instancia = nuevaInstancia;
        }
    }

    private Object readResolve() {
        setInstancia(this);
        return getInstancia();
    }

    //-------------------------------------------------------------------------------------
    // Getters y Setters
    //-------------------------------------------------------------------------------------

    public List<Jugador> getJugadores() {
        return jugadores;
    }

    public Jugador getJugador1() {
        return jugador1;
    }

    public Jugador getJugador2() {
        return jugador2;
    }

    public Tablero getTablero() {
        return tablero;
    }

    public EstadoJuego getEstadoActual() {
        return estadoActual;
    }

    public void cambiarEstado(EstadoJuego nuevoEstado) {
        this.estadoActual = nuevoEstado;
    }

    public Fase getFase() {
        return estadoActual.getFase();
    }

    public String getAliasGanador() {
        return aliasGanador;
    }

    public int getFichasColocadasJugador1() {
        return fichasColocadasJugador1;
    }

    public int getFichasColocadasJugador2() {
        return fichasColocadasJugador2;
    }

    public boolean isEliminarFichas() {
        return estadoActual.permiteEliminarFicha();
    }

    public int getFichasEliminadasJugador1() {
        return fichasEliminadasJugador1;
    }

    public int getFichasEliminadasJugador2() {
        return fichasEliminadasJugador2;
    }

    public String[] getUltimoMovimientoPosiciones() {
        return ultimoMovimientoPosiciones;
    }

    public String getUltimoJugador() {
        return ultimoJugador;
    }

    public String getUltimaCasilla() {
        return ultimaCasilla;
    }

    //-------------------------------------------------------------------------------------
    // Metodos de clase
    //-------------------------------------------------------------------------------------

    public Jugador buscarJugador(String alias){
        for (Jugador jugador : jugadores) {
            if (jugador.getAlias().equalsIgnoreCase(alias)) {
                return jugador;
            }
        }
        return null;
    }

    public void cambiarTurno (String alias) throws RemoteException {
        Jugador variableLocal;
        if (this.jugador1.getAlias().equals(alias))
        {
           variableLocal = jugador2;
        } else {
            variableLocal = jugador1;
        }
        this.turnoDeJugador = variableLocal.getAlias();
        System.out.println(variableLocal.getAlias());
        notificarObservadores(Eventos.CAMBIOTURNO);
        this.isSegundaFase();
        this.isFinDePartida();
        this.ejecutarTurnoBotSiCorresponde();
    }

    public boolean aliasEsValido(String alias) {
        return (jugador1 != null && jugador1.getAlias().equalsIgnoreCase(alias)) ||
                (jugador2 != null && jugador2.getAlias().equalsIgnoreCase(alias));
    }

    public String obtenerTurnoActual() {
        return this.turnoDeJugador;
    }

    protected ValidadorJugada getCadenaIngresar() {
        if (cadenaIngresar == null) {
            cadenaIngresar = new ValidadorJugadorActivo();
            cadenaIngresar
                    .enlazarSiguiente(new ValidadorTurno())
                    .enlazarSiguiente(new ValidadorPosicionValida())
                    .enlazarSiguiente(new ValidadorCasillaLibre());
        }
        return cadenaIngresar;
    }

    protected ValidadorJugada getCadenaMover() {
        if (cadenaMover == null) {
            cadenaMover = new ValidadorJugadorActivo();
            cadenaMover
                    .enlazarSiguiente(new ValidadorTurno())
                    .enlazarSiguiente(new ValidadorPosicionValida())
                    .enlazarSiguiente(new ValidadorFichaPropia())
                    .enlazarSiguiente(new ValidadorCasillaLibre())
                    .enlazarSiguiente(new ValidadorAdyacencia());
        }
        return cadenaMover;
    }

    protected ValidadorJugada getCadenaEliminar() {
        if (cadenaEliminar == null) {
            cadenaEliminar = new ValidadorJugadorActivo();
            cadenaEliminar
                    .enlazarSiguiente(new ValidadorTurno())
                    .enlazarSiguiente(new ValidadorPosicionValida())
                    .enlazarSiguiente(new ValidadorFichaRival())
                    .enlazarSiguiente(new ValidadorProteccionMolino());
        }
        return cadenaEliminar;
    }

    //-------------------------------------------------------------------------------------
    // Metodos Administrativos
    //-------------------------------------------------------------------------------------

    @Override
    public boolean jugadorBlancas(String alias) throws RemoteException {
        if (jugador1 == null) {
            jugador1 = buscarJugador(alias);
            if (jugador1 != null) {
                arrancaJuego();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean jugadorNegras(String alias) throws RemoteException {
        if (jugador2 == null) {
            jugador2 = buscarJugador(alias);
            if (jugador2 != null) {
                arrancaJuego();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean jugarContraBot(String aliasJugador, String dificultad) throws RemoteException {
        if (jugador1 != null || jugador2 != null) {
            return false;
        }
        Jugador jugadorHumano = buscarJugador(aliasJugador);
        DificultadBot nivel = DificultadBot.fromString(dificultad);
        if (jugadorHumano == null || nivel == null) {
            return false;
        }

        String nombreBot = (nivel == DificultadBot.FACIL) ? ALIAS_BOT_FACIL : ALIAS_BOT_INTERMEDIO;
        Jugador botJugador = buscarJugador(nombreBot);
        if (botJugador == null) {
            botJugador = new Jugador(nombreBot, "__bot__");
            jugadores.add(botJugador);
        }

        this.estrategiaBot = (nivel == DificultadBot.FACIL) ? new BotFacil() : new BotIntermedio();
        this.aliasBot = botJugador.getAlias();
        this.jugador1 = jugadorHumano;
        this.jugador2 = botJugador;
        arrancaJuego();
        return true;
    }

    private void ejecutarTurnoBotSiCorresponde() throws RemoteException {
        if (botEjecutando || estrategiaBot == null || aliasBot == null) {
            return;
        }
        if (!Objects.equals(turnoDeJugador, aliasBot) || estadoActual.getFase() == Fase.FINALIZADO) {
            return;
        }

        botEjecutando = true;
        try {
            int maxAcciones = 4;
            while (maxAcciones-- > 0
                    && aliasBot != null
                    && Objects.equals(turnoDeJugador, aliasBot)
                    && estadoActual.getFase() != Fase.FINALIZADO) {
                String aliasRival = (jugador1 != null && Objects.equals(jugador1.getAlias(), aliasBot))
                        ? (jugador2 != null ? jugador2.getAlias() : null)
                        : (jugador1 != null ? jugador1.getAlias() : null);

                boolean ejecutado = false;
                if (estadoActual.permiteEliminarFicha()) {
                    Posicion objetivo = estrategiaBot.elegirFichaAEliminar(tablero, aliasBot, aliasRival);
                    if (objetivo != null) {
                        ejecutado = eliminarFicha(objetivo.name(), aliasBot);
                    }
                } else if (estadoActual.getFase() == Fase.PRIMERA_FASE) {
                    Posicion destino = estrategiaBot.elegirPosicionIngreso(tablero, aliasBot, aliasRival);
                    if (destino != null) {
                        ejecutado = ingresarFicha(destino.name(), aliasBot);
                    }
                } else if (estadoActual.getFase() == Fase.SEGUNDA_FASE) {
                    MovimientoBot mov = estrategiaBot.elegirMovimiento(tablero, aliasBot, aliasRival);
                    if (mov != null && mov.getOrigen() != null && mov.getDestino() != null) {
                        ejecutado = moverFicha(mov.getOrigen().name(), mov.getDestino().name(), aliasBot);
                    }
                }

                if (!ejecutado) {
                    break;
                }
            }
        } finally {
            botEjecutando = false;
        }
    }

    private void arrancaJuego() throws RemoteException {
        if (jugador1 != null && jugador2 != null) {
            cambiarEstado(new EstadoPrimeraFase());
            this.turnoDeJugador = jugador1.getAlias();
            notificarObservadores(Eventos.COMIENZO);
        }
    }

    @Override
    public boolean registrarNuevoJugador(String alias, String contrasena) throws RemoteException {
        for (Jugador jugador : jugadores) {
            if (jugador.getAlias().equalsIgnoreCase(alias)) {
                return false;
            }
        }
        jugadores.add(new Jugador(alias, contrasena));
        return true;
    }

    @Override
    public boolean iniciarSesion(String alias, String contrasena) throws RemoteException {
        for (Jugador jugador : jugadores) {
            if (jugador.iniciarSesion(alias, contrasena)) {
                return true;
            }
        }
        return false;
    }

    //-------------------------------------------------------------------------------------
    // Metodos de Juego
    //-------------------------------------------------------------------------------------

    @Override
    public boolean ingresarFicha(String posicion, String alias) throws RemoteException {
        return this.estadoActual.ingresarFicha(this, posicion, alias);
    }

    public boolean ejecutarIngresoFicha(String posicion, String alias) throws RemoteException {
        if (!getCadenaIngresar().validar(new SolicitudJugada(this, this.tablero, alias, posicion))) {
            return false;
        }
        Jugador jugador = buscarJugador(alias);
        boolean sePudoRealizar = this.tablero.ingresarFicha(alias, posicion);
        if (sePudoRealizar) {
            if (jugador.getAlias().equals(jugador1.getAlias())) {
                this.fichasColocadasJugador1++;
            } else if (jugador.getAlias().equals(jugador2.getAlias())) {
                this.fichasColocadasJugador2++;
            }
            this.ultimaCasilla = posicion;
            this.ultimoJugador = alias;
            notificarObservadores(Eventos.INGRESOFICHA);
            if (!this.tablero.verificarSiHayMolino()) {
                this.cambiarTurno(alias);
            } else {
                cambiarEstado(new EstadoEliminandoFicha(Fase.PRIMERA_FASE));
                notificarObservadores(Eventos.MOLINO);
            }
        }
        return sePudoRealizar;
    }

    @Override
    public boolean moverFicha(String posicionA, String posicionB, String alias) throws RemoteException {
        return this.estadoActual.moverFicha(this, posicionA, posicionB, alias);
    }

    public boolean ejecutarMovimientoFicha(String posicionA, String posicionB, String alias) throws RemoteException {
        if (!getCadenaMover().validar(new SolicitudJugada(this, this.tablero, alias, posicionA, posicionB))) {
            return false;
        }
        boolean sePudoRealizar = this.tablero.moverFicha(alias, posicionA, posicionB);
        if (sePudoRealizar) {
            this.ultimoMovimientoPosiciones = new String[] {posicionA, posicionB};
            this.ultimoJugador = alias;
            notificarObservadores(Eventos.MUEVEFICHA);
            if (!this.tablero.verificarSiHayMolino()) {
                this.cambiarTurno(alias);
            } else {
                cambiarEstado(new EstadoEliminandoFicha(Fase.SEGUNDA_FASE));
                notificarObservadores(Eventos.MOLINO);
            }
        }
        return sePudoRealizar;
    }

    @Override
    public boolean eliminarFicha(String posicion, String alias) throws RemoteException {
        return this.estadoActual.eliminarFicha(this, posicion, alias);
    }

    public boolean ejecutarEliminacionFicha(String posicion, String alias, Fase fasePrevia) throws RemoteException {
        if (!getCadenaEliminar().validar(new SolicitudJugada(this, this.tablero, alias, posicion))) {
            return false;
        }
        boolean eliminada = this.tablero.eliminarFichaRival(alias, posicion);
        if (eliminada) {
            this.ultimaCasilla = posicion;
            this.ultimoJugador = alias;
            cambiarEstado(fasePrevia == Fase.PRIMERA_FASE ? new EstadoPrimeraFase() : new EstadoSegundaFase());
            notificarObservadores(Eventos.FICHAELIMINADA);
            if (Objects.equals(this.jugador1.getAlias(), alias)) {
                this.fichasEliminadasJugador1 += 1;
            } else if (Objects.equals(this.jugador2.getAlias(), alias)) {
                this.fichasEliminadasJugador2 += 1;
            }
            this.cambiarTurno(alias);
        }
        return eliminada;
    }

    @Override
    public String consultarUltimaCasilla() throws RemoteException {
        return this.ultimaCasilla;
    }

    @Override
    public String consultarUltimoJugador() throws RemoteException {
        return this.ultimoJugador;
    }

    @Override
    public String[] consultarUltimoMovimiento() throws RemoteException {
        return this.ultimoMovimientoPosiciones;
    }

    @Override
    public Color consultarColor(String alias) throws RemoteException{
        if (jugador1 != null && Objects.equals(alias, jugador1.getAlias())) {
            return Color.WHITE;
        } else if (jugador2 != null && Objects.equals(alias, jugador2.getAlias())) {
            return Color.BLACK;
        }
        return null;
    }

    @Override
    public String consultarGanador() throws RemoteException {return this.aliasGanador;}

    @Override
    public String getTurnoDeJugador() throws RemoteException {
        return this.turnoDeJugador;
    }

    @Override
    public void reiniciar() throws RemoteException {
        // Reiniciar jugadores
        this.jugador1 = null;
        this.jugador2 = null;

        // Reiniciar tablero
        this.tablero = new Tablero();

        // Resetear estado del juego
        cambiarEstado(new EstadoSinComenzar());
        this.aliasGanador = null;
        this.turnoDeJugador = null;
        this.fichasEliminadasJugador1 = 0;
        this.fichasEliminadasJugador2 = 0;
        this.fichasColocadasJugador1 = 0;
        this.fichasColocadasJugador2 = 0;

        this.ultimoMovimientoPosiciones = null;
        this.ultimoJugador = null;
        this.ultimaCasilla = null;
        this.estrategiaBot = null;
        this.aliasBot = null;
        this.botEjecutando = false;
    }

    @Override
    public String[] listarTop5() throws RemoteException {
        // Crear una copia para no modificar la lista original
        List<Jugador> copia = new ArrayList<>(jugadores);

        // Ordenar de mayor a menor según partidas ganadas
        copia.sort((j1, j2) -> Integer.compare(j2.getPartidasGanadas(), j1.getPartidasGanadas()));

        // Determinar el tamaño del top (máximo 5)
        int limite = Math.min(5, copia.size());
        String[] top5 = new String[limite];

        // Armar el array con los resultados
        for (int i = 0; i < limite; i++) {
            Jugador jugador = copia.get(i);
            top5[i] = jugador.getAlias() + " " + jugador.getPartidasGanadas();
        }

        return top5;
    }

    @Override
    public boolean rendirse(String alias) throws RemoteException {
        return this.estadoActual.rendirse(this, alias);
    }

    public boolean ejecutarRendicion(String alias) throws RemoteException {
        if (!aliasEsValido(alias)) {
            return false;
        }
        if (jugador1.getAlias().equalsIgnoreCase(alias)) {
            this.aliasGanador = jugador2.getAlias();
            jugador2.sumarVictoria();
        } else {
            this.aliasGanador = jugador1.getAlias();
            jugador1.sumarVictoria();
        }
        cambiarEstado(new EstadoFinalizado());
        notificarObservadores(Eventos.GANADOR);
        return true;
    }

    @Override
    public boolean continuarPartida() throws RemoteException {
        MementoJuego memento = administradorGuardados.obtenerUltimo();
        if (memento != null) {
            restaurarMemento(memento);
            return true;
        }
        return false;
    }

    @Override
    public void guardarPartida() throws RemoteException {
        administradorGuardados.guardar(crearMemento());
        reiniciar();
    }

    public MementoJuego crearMemento() {
        return new MementoJuego(new SnapshotInterno(this));
    }

    public void restaurarMemento(MementoJuego memento) {
        if (memento == null) {
            return;
        }
        SnapshotInterno snapshot = memento.restaurarSnapshot();
        this.jugadores = snapshot.jugadores;
        this.jugador1 = snapshot.jugador1;
        this.jugador2 = snapshot.jugador2;
        this.tablero = snapshot.tablero;
        this.estadoActual = snapshot.estadoActual;
        this.aliasGanador = snapshot.aliasGanador;
        this.fichasColocadasJugador1 = snapshot.fichasColocadasJugador1;
        this.fichasColocadasJugador2 = snapshot.fichasColocadasJugador2;
        this.turnoDeJugador = snapshot.turnoDeJugador;
        this.fichasEliminadasJugador1 = snapshot.fichasEliminadasJugador1;
        this.fichasEliminadasJugador2 = snapshot.fichasEliminadasJugador2;
        this.ultimoMovimientoPosiciones = snapshot.ultimoMovimientoPosiciones;
        this.ultimoJugador = snapshot.ultimoJugador;
        this.ultimaCasilla = snapshot.ultimaCasilla;
        this.estrategiaBot = snapshot.estrategiaBot;
        this.aliasBot = snapshot.aliasBot;
        this.botEjecutando = false;
    }

    public static class MementoJuego implements Serializable {
        private static final long serialVersionUID = 1L;
        private final byte[] estadoSerializado;

        private MementoJuego(SnapshotInterno snapshot) {
            try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
                 ObjectOutputStream oos = new ObjectOutputStream(baos)) {
                oos.writeObject(snapshot);
                this.estadoSerializado = baos.toByteArray();
            } catch (IOException e) {
                throw new IllegalStateException("No se pudo crear el memento de la partida.", e);
            }
        }

        private SnapshotInterno restaurarSnapshot() {
            try (ByteArrayInputStream bais = new ByteArrayInputStream(estadoSerializado);
                 ObjectInputStream ois = new ObjectInputStream(bais)) {
                return (SnapshotInterno) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                throw new IllegalStateException("No se pudo restaurar el memento de la partida.", e);
            }
        }
    }

    private static class SnapshotInterno implements Serializable {
        private static final long serialVersionUID = 1L;
        private final List<Jugador> jugadores;
        private final Jugador jugador1;
        private final Jugador jugador2;
        private final Tablero tablero;
        private final EstadoJuego estadoActual;
        private final String aliasGanador;
        private final int fichasColocadasJugador1;
        private final int fichasColocadasJugador2;
        private final String turnoDeJugador;
        private final int fichasEliminadasJugador1;
        private final int fichasEliminadasJugador2;
        private final String[] ultimoMovimientoPosiciones;
        private final String ultimoJugador;
        private final String ultimaCasilla;
        private final EstrategiaBot estrategiaBot;
        private final String aliasBot;

        private SnapshotInterno(Juego juego) {
            this.jugadores = new ArrayList<>(juego.jugadores);
            this.jugador1 = juego.jugador1;
            this.jugador2 = juego.jugador2;
            this.tablero = juego.tablero;
            this.estadoActual = juego.estadoActual;
            this.aliasGanador = juego.aliasGanador;
            this.fichasColocadasJugador1 = juego.fichasColocadasJugador1;
            this.fichasColocadasJugador2 = juego.fichasColocadasJugador2;
            this.turnoDeJugador = juego.turnoDeJugador;
            this.fichasEliminadasJugador1 = juego.fichasEliminadasJugador1;
            this.fichasEliminadasJugador2 = juego.fichasEliminadasJugador2;
            this.ultimoMovimientoPosiciones = juego.ultimoMovimientoPosiciones;
            this.ultimoJugador = juego.ultimoJugador;
            this.ultimaCasilla = juego.ultimaCasilla;
            this.estrategiaBot = juego.estrategiaBot;
            this.aliasBot = juego.aliasBot;
        }
    }

    @Override
    public String[] posicionesJugador(String alias) throws RemoteException {
        List<String> posiciones = tablero.obtenerPosicionesDeAlias(alias);
        return posiciones.toArray(new String[0]);
    }

    @Override
    public String[] posicionesContrarias(String alias) throws RemoteException {
        String aliasContrario = null;
        if (jugador1 != null && jugador1.getAlias().equals(alias) && jugador2 != null) {
            aliasContrario = jugador2.getAlias();
        } else if (jugador2 != null && jugador2.getAlias().equals(alias) && jugador1 != null) {
            aliasContrario = jugador1.getAlias();
        }

        if (aliasContrario != null) {
            List<String> posiciones = tablero.obtenerPosicionesDeAlias(aliasContrario);
            return posiciones.toArray(new String[0]);
        }

        return new String[0];
    }

    @Override
    public Fase consultarFase() throws RemoteException {
        return this.estadoActual.getFase();
    }

    @Override
    public boolean consultarModoEliminar() throws RemoteException {
        return this.estadoActual.permiteEliminarFicha();
    }

    @Override
    public String[] consultarAdyacentesLibres(String posicion) throws RemoteException {
        Posicion pos = this.tablero.transformarPosicion(posicion);
        List<Posicion> libres = this.tablero.obtenerPosicionesAdyacentesLibres(pos);
        String[] resultado = new String[libres.size()];
        for (int i = 0; i < libres.size(); i++) {
            resultado[i] = libres.get(i).name();
        }
        return resultado;
    }

    @Override
    public String[] consultarPosicionesEnMolino() throws RemoteException {
        return this.tablero.obtenerPosicionesEnMolino().toArray(new String[0]);
    }

    @Override
    public int consultarFichasPorColocar(String alias) throws RemoteException {
        if (jugador1 != null && Objects.equals(alias, jugador1.getAlias())) {
            return Math.max(0, 9 - this.fichasColocadasJugador1);
        }
        if (jugador2 != null && Objects.equals(alias, jugador2.getAlias())) {
            return Math.max(0, 9 - this.fichasColocadasJugador2);
        }
        return 0;
    }

    @Override
    public int consultarFichasEliminadas(String alias) throws RemoteException {
        if (jugador1 != null && Objects.equals(alias, jugador1.getAlias())) {
            return this.fichasEliminadasJugador1;
        }
        if (jugador2 != null && Objects.equals(alias, jugador2.getAlias())) {
            return this.fichasEliminadasJugador2;
        }
        return 0;
    }

    @Override
    public String consultarJugadorBlancas() throws RemoteException {
        return this.jugador1 != null ? this.jugador1.getAlias() : null;
    }

    @Override
    public String consultarJugadorNegras() throws RemoteException {
        return this.jugador2 != null ? this.jugador2.getAlias() : null;
    }

    private void isSegundaFase() throws RemoteException {
        if (this.fichasColocadasJugador1 >= 9 && this.fichasColocadasJugador2 >= 9
                && this.estadoActual.getFase() == Fase.PRIMERA_FASE
                && !this.estadoActual.permiteEliminarFicha()) {
            cambiarEstado(new EstadoSegundaFase());
            System.out.println(this.estadoActual.getFase());
            notificarObservadores(Eventos.SEGUNDAFASE);
        }
    }

    private void isFinDePartida() throws RemoteException {
        if (this.estadoActual.getFase() != Fase.SEGUNDA_FASE || this.estadoActual.permiteEliminarFicha()) {
            return;
        }

        Jugador ganador = null;
        if (this.fichasEliminadasJugador1 >= 7) {
            ganador = this.jugador1;
        } else if (this.fichasEliminadasJugador2 >= 7) {
            ganador = this.jugador2;
        } else if (this.turnoDeJugador != null && !this.tablero.tieneMovimientosDisponibles(this.turnoDeJugador)) {
            if (this.jugador1 != null && this.jugador1.getAlias().equals(this.turnoDeJugador)) {
                ganador = this.jugador2;
            } else if (this.jugador2 != null && this.jugador2.getAlias().equals(this.turnoDeJugador)) {
                ganador = this.jugador1;
            }
        }

        if (ganador != null) {
            this.aliasGanador = ganador.getAlias();
            ganador.sumarVictoria();
            this.administradorGuardados.limpiar();
            cambiarEstado(new EstadoFinalizado());
            notificarObservadores(Eventos.GANADOR);
        }
    }
}




