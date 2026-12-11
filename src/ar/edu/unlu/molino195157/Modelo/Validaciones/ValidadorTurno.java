package ar.edu.unlu.molino195157.Modelo.Validaciones;

import java.util.Objects;

public class ValidadorTurno extends ValidadorJugada {
    @Override
    protected boolean esValido(SolicitudJugada solicitud) {
        String turnoActual = solicitud.getJuego().obtenerTurnoActual();
        return Objects.equals(solicitud.getAlias(), turnoActual);
    }
}
