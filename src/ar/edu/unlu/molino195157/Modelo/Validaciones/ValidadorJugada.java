package ar.edu.unlu.molino195157.Modelo.Validaciones;

public abstract class ValidadorJugada {
    private ValidadorJugada siguiente;

    public ValidadorJugada enlazarSiguiente(ValidadorJugada siguiente) {
        this.siguiente = siguiente;
        return siguiente;
    }

    public final boolean validar(SolicitudJugada solicitud) {
        if (!esValido(solicitud)) {
            return false;
        }
        return siguiente == null || siguiente.validar(solicitud);
    }

    protected abstract boolean esValido(SolicitudJugada solicitud);
}
