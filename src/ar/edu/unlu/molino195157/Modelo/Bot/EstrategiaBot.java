package ar.edu.unlu.molino195157.Modelo.Bot;

import ar.edu.unlu.molino195157.Modelo.Clases.Tablero;
import ar.edu.unlu.molino195157.Modelo.Enums.Posicion;

import java.io.Serializable;

/**
 * Contrato del patrón Strategy para la toma de decisiones del oponente Bot.
 */
public interface EstrategiaBot extends Serializable {

    Posicion elegirPosicionIngreso(Tablero tablero, String aliasBot, String aliasRival);

    MovimientoBot elegirMovimiento(Tablero tablero, String aliasBot, String aliasRival);

    Posicion elegirFichaAEliminar(Tablero tablero, String aliasBot, String aliasRival);

    DificultadBot getDificultad();
}
