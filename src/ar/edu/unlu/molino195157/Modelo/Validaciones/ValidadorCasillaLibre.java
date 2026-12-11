package ar.edu.unlu.molino195157.Modelo.Validaciones;

import ar.edu.unlu.molino195157.Modelo.Enums.Posicion;

public class ValidadorCasillaLibre extends ValidadorJugada {
    @Override
    protected boolean esValido(SolicitudJugada solicitud) {
        String posicionObjetivo = solicitud.getPosicionDestino() != null
                ? solicitud.getPosicionDestino()
                : solicitud.getPosicionOrigen();
        Posicion pos = solicitud.getTablero().transformarPosicion(posicionObjetivo);
        return !solicitud.getTablero().obtenerCasilla(pos).isOcupado();
    }
}
