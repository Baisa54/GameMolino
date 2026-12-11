package ar.edu.unlu.molino195157.Modelo.Validaciones;

import ar.edu.unlu.molino195157.Modelo.Enums.Posicion;

public class ValidadorPosicionValida extends ValidadorJugada {
    @Override
    protected boolean esValido(SolicitudJugada solicitud) {
        Posicion origen = solicitud.getTablero().transformarPosicion(solicitud.getPosicionOrigen());
        if (origen == Posicion.POSICION_NULA) {
            return false;
        }
        if (solicitud.getPosicionDestino() != null) {
            Posicion destino = solicitud.getTablero().transformarPosicion(solicitud.getPosicionDestino());
            return destino != Posicion.POSICION_NULA;
        }
        return true;
    }
}
