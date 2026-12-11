package ar.edu.unlu.molino195157.Modelo.Validaciones;

import ar.edu.unlu.molino195157.Modelo.Clases.Juego;
import ar.edu.unlu.molino195157.Modelo.Clases.Tablero;

public class SolicitudJugada {
    private final Juego juego;
    private final Tablero tablero;
    private final String alias;
    private final String posicionOrigen;
    private final String posicionDestino;

    public SolicitudJugada(Juego juego, Tablero tablero, String alias, String posicion) {
        this(juego, tablero, alias, posicion, null);
    }

    public SolicitudJugada(Juego juego, Tablero tablero, String alias, String posicionOrigen, String posicionDestino) {
        this.juego = juego;
        this.tablero = tablero;
        this.alias = alias;
        this.posicionOrigen = posicionOrigen;
        this.posicionDestino = posicionDestino;
    }

    public Juego getJuego() {
        return juego;
    }

    public Tablero getTablero() {
        return tablero;
    }

    public String getAlias() {
        return alias;
    }

    public String getPosicionOrigen() {
        return posicionOrigen;
    }

    public String getPosicionDestino() {
        return posicionDestino;
    }
}
