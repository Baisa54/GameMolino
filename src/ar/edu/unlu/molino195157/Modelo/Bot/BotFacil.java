package ar.edu.unlu.molino195157.Modelo.Bot;

import ar.edu.unlu.molino195157.Modelo.Clases.Casilla;
import ar.edu.unlu.molino195157.Modelo.Clases.Tablero;
import ar.edu.unlu.molino195157.Modelo.Enums.Posicion;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Estrategia fácil: selecciona jugadas legales aleatorias respetando todas las reglas.
 */
public class BotFacil implements EstrategiaBot {
    private static final long serialVersionUID = 1L;

    private transient Random random;

    public BotFacil() {
        this.random = new Random();
    }

    public BotFacil(Random random) {
        this.random = random;
    }

    private Random getRandom() {
        if (random == null) {
            random = new Random();
        }
        return random;
    }

    @Override
    public Posicion elegirPosicionIngreso(Tablero tablero, String aliasBot, String aliasRival) {
        List<Posicion> libres = tablero.obtenerPosicionesLibres();
        if (libres.isEmpty()) {
            return null;
        }
        return libres.get(getRandom().nextInt(libres.size()));
    }

    @Override
    public MovimientoBot elegirMovimiento(Tablero tablero, String aliasBot, String aliasRival) {
        List<MovimientoBot> movimientos = new ArrayList<>();
        for (Posicion pos : Posicion.values()) {
            if (pos == Posicion.POSICION_NULA) {
                continue;
            }
            Casilla casilla = tablero.obtenerCasilla(pos);
            if (casilla.isOcupado() && Objects.equals(aliasBot, casilla.getBando())) {
                for (Posicion destino : tablero.obtenerPosicionesAdyacentesLibres(pos)) {
                    movimientos.add(new MovimientoBot(pos, destino));
                }
            }
        }
        if (movimientos.isEmpty()) {
            return null;
        }
        return movimientos.get(getRandom().nextInt(movimientos.size()));
    }

    @Override
    public Posicion elegirFichaAEliminar(Tablero tablero, String aliasBot, String aliasRival) {
        List<Posicion> candidatas = new ArrayList<>();
        for (Posicion pos : Posicion.values()) {
            if (pos == Posicion.POSICION_NULA) {
                continue;
            }
            if (tablero.puedeEliminarseFicha(aliasBot, pos)) {
                candidatas.add(pos);
            }
        }
        if (candidatas.isEmpty()) {
            return null;
        }
        return candidatas.get(getRandom().nextInt(candidatas.size()));
    }

    @Override
    public DificultadBot getDificultad() {
        return DificultadBot.FACIL;
    }
}
