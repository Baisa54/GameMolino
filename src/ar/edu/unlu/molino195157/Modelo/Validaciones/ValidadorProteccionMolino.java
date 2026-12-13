package ar.edu.unlu.molino195157.Modelo.Validaciones;

import ar.edu.unlu.molino195157.Modelo.Clases.Tablero;
import ar.edu.unlu.molino195157.Modelo.Enums.Posicion;

/**
 * Impide eliminar una ficha rival que forma parte de un molino activo,
 * salvo que todas las fichas del rival estén actualmente en molinos.
 */
public class ValidadorProteccionMolino extends ValidadorJugada {
    @Override
    protected boolean esValido(SolicitudJugada solicitud) {
        Tablero tablero = solicitud.getTablero();
        Posicion pos = tablero.transformarPosicion(solicitud.getPosicionOrigen());
        return tablero.puedeEliminarseFicha(solicitud.getAlias(), pos);
    }
}
