package ar.edu.unlu.molino195157.Modelo.Validaciones;

import ar.edu.unlu.molino195157.Modelo.Enums.Posicion;

public class ValidadorAdyacencia extends ValidadorJugada {
    @Override
    protected boolean esValido(SolicitudJugada solicitud) {
        Posicion origen = solicitud.getTablero().transformarPosicion(solicitud.getPosicionOrigen());
        Posicion destino = solicitud.getTablero().transformarPosicion(solicitud.getPosicionDestino());
        return solicitud.getTablero().obtenerCasilla(origen).esPosicionAdyacente(destino);
    }
}
