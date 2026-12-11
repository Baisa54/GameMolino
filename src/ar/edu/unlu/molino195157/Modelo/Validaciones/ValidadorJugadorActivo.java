package ar.edu.unlu.molino195157.Modelo.Validaciones;

public class ValidadorJugadorActivo extends ValidadorJugada {
    @Override
    protected boolean esValido(SolicitudJugada solicitud) {
        return solicitud.getAlias() != null && solicitud.getJuego().aliasEsValido(solicitud.getAlias());
    }
}
