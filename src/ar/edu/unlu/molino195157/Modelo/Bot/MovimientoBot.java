package ar.edu.unlu.molino195157.Modelo.Bot;

import ar.edu.unlu.molino195157.Modelo.Enums.Posicion;

import java.io.Serializable;

/**
 * Representa un desplazamiento de ficha (origen -> destino) decidido por un Bot.
 */
public class MovimientoBot implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Posicion origen;
    private final Posicion destino;

    public MovimientoBot(Posicion origen, Posicion destino) {
        this.origen = origen;
        this.destino = destino;
    }

    public Posicion getOrigen() {
        return origen;
    }

    public Posicion getDestino() {
        return destino;
    }
}
