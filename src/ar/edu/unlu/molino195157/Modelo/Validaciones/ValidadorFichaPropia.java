package ar.edu.unlu.molino195157.Modelo.Validaciones;

import ar.edu.unlu.molino195157.Modelo.Clases.Casilla;
import ar.edu.unlu.molino195157.Modelo.Enums.Posicion;

import java.util.Objects;

public class ValidadorFichaPropia extends ValidadorJugada {
    @Override
    protected boolean esValido(SolicitudJugada solicitud) {
        Posicion origen = solicitud.getTablero().transformarPosicion(solicitud.getPosicionOrigen());
        Casilla casilla = solicitud.getTablero().obtenerCasilla(origen);
        return casilla.isOcupado() && Objects.equals(casilla.getBando(), solicitud.getAlias());
    }
}
